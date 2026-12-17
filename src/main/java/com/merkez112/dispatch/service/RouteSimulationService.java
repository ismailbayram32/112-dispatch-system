package com.merkez112.dispatch.service;

import com.merkez112.dispatch.entity.Dispatch;
import com.merkez112.dispatch.entity.Facility;
import com.merkez112.dispatch.entity.Incident;
import com.merkez112.dispatch.entity.Location;
import com.merkez112.dispatch.entity.Team;
import com.merkez112.dispatch.enums.IncidentStatus;
import com.merkez112.dispatch.enums.TeamStatus;
import com.merkez112.dispatch.enums.TeamType;
import com.merkez112.dispatch.repository.DispatchRepository;
import com.merkez112.dispatch.repository.FacilityRepository;
import com.merkez112.dispatch.repository.IncidentRepository;
import com.merkez112.dispatch.repository.TeamRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RouteSimulationService {

    private static final Logger log = LoggerFactory.getLogger(RouteSimulationService.class);
    private static final int SCENE_WAIT = 8;    // sahnede 8 saniye bekle

    private final ConcurrentHashMap<Long, SimulationState> simulations = new ConcurrentHashMap<>();

    private final TeamRepository teamRepository;
    private final DispatchRepository dispatchRepository;
    private final IncidentRepository incidentRepository;
    private final FacilityRepository facilityRepository;
    private final SimpMessagingTemplate ws;

    public RouteSimulationService(TeamRepository teamRepository,
                                  DispatchRepository dispatchRepository,
                                  IncidentRepository incidentRepository,
                                  FacilityRepository facilityRepository,
                                  SimpMessagingTemplate ws) {
        this.teamRepository = teamRepository;
        this.dispatchRepository = dispatchRepository;
        this.incidentRepository = incidentRepository;
        this.facilityRepository = facilityRepository;
        this.ws = ws;
    }

    // --- State ---

    private static class SimulationState {
        long teamId;
        long dispatchId;
        Long baseFacilityId;
        TeamType teamType;
        List<double[]> outbound;
        List<double[]> ret;
        int index;
        int step;
        boolean returning = false;
        int waitTicks = 0;
        int routeTick = 0; // periyodik route yayını için
    }

    // --- Public API ---

    public void start(Team team, Incident incident, Dispatch dispatch, List<double[]> waypoints) {
        SimulationState state = new SimulationState();
        state.teamId         = team.getId();
        state.dispatchId     = dispatch.getId();
        state.teamType       = team.getType();
        state.baseFacilityId = team.getBaseFacility() != null ? team.getBaseFacility().getId() : null;
        state.outbound       = waypoints;
        List<double[]> reversed = new ArrayList<>(waypoints);
        Collections.reverse(reversed);
        state.ret   = reversed;
        state.index = 0;
        // Kaç waypoint olursa olsun ~40 saniyede varış
        state.step  = Math.max(1, waypoints.size() / 40);

        simulations.put(dispatch.getId(), state);
        log.info("Simülasyon başladı: dispatch#{} ekip#{} ({} waypoint, adım={})",
                dispatch.getId(), team.getId(), waypoints.size(), state.step);

        sendRoute(state.teamId, waypoints, true, false);
    }

    public void stop(Long dispatchId) {
        SimulationState removed = simulations.remove(dispatchId);
        if (removed != null) {
            sendRoute(removed.teamId, null, false, false);
            log.info("Simülasyon durduruldu: dispatch#{}", dispatchId);
        }
    }

    // --- Scheduler ---

    @Scheduled(fixedRate = 1000)
    public void tick() {
        simulations.forEach((dispatchId, state) -> {

            // Sahne bekleme fazı
            if (state.waitTicks > 0) {
                state.waitTicks--;
                if (state.waitTicks == 0) {
                    startReturn(state);
                }
                return;
            }

            // Hareket et
            List<double[]> path = state.returning ? state.ret : state.outbound;
            state.index = Math.min(state.index + state.step, path.size() - 1);
            double[] pos = path.get(state.index);
            boolean arrived = state.index >= path.size() - 1;

            // Rotayı ilk 3 tick'te ve sonra her 5 tick'te yeniden gönder.
            // start() async thread'den gönderdiği için frontend bağlantı yarışını kaybedebilir;
            // scheduler thread'den periyodik yayın bunu garantiler.
            state.routeTick++;
            if (state.routeTick <= 3 || state.routeTick % 5 == 0) {
                sendRoute(state.teamId, path, true, state.returning);
            }

            // DB + WebSocket: konum güncelle
            teamRepository.findById(state.teamId).ifPresent(t -> {
                Location loc = new Location();
                loc.setLatitude(pos[0]);
                loc.setLongitude(pos[1]);
                t.setLastKnownLocation(loc);

                if (arrived && !state.returning) t.setStatus(TeamStatus.MUDAHALE_EDIYOR);
                if (arrived && state.returning)  t.setStatus(TeamStatus.MUSAIT);

                ws.convertAndSend("/topic/teams", teamRepository.save(t));
            });

            if (arrived) {
                if (!state.returning) {
                    onArrivedAtScene(state);
                } else {
                    onReturnedHome(state, dispatchId);
                }
            }
        });
    }

    // --- Olay yardımcıları ---

    private void onArrivedAtScene(SimulationState state) {
        dispatchRepository.findById(state.dispatchId).ifPresent(d -> {
            d.setArrivedAtSceneAt(LocalDateTime.now());
            dispatchRepository.save(d);
        });
        state.waitTicks = SCENE_WAIT;
        log.info("Ekip#{} sahnede (dispatch#{}), {}sn bekliyor", state.teamId, state.dispatchId, SCENE_WAIT);
    }

    private void startReturn(SimulationState state) {
        state.returning = true;
        state.index = 0;
        teamRepository.findById(state.teamId).ifPresent(t -> {
            t.setStatus(TeamStatus.MERKEZE_DONUYOR);
            ws.convertAndSend("/topic/teams", teamRepository.save(t));
        });
        sendRoute(state.teamId, state.ret, true, true);
        log.info("Ekip#{} merkeze dönüyor", state.teamId);
    }

    private void onReturnedHome(SimulationState state, Long dispatchId) {
        dispatchRepository.findById(dispatchId).ifPresent(d -> {
            d.setCompletedAt(LocalDateTime.now());
            dispatchRepository.save(d);

            // Incident'ı taze yükle — detached entity cascade sorununu önler
            Long incidentId = d.getIncident().getId();
            incidentRepository.findById(incidentId).ifPresent(incident -> {
                incident.setStatus(IncidentStatus.COZULDU);
                Incident saved = incidentRepository.save(incident);
                ws.convertAndSend("/topic/incidents", saved);
                log.info("Vaka#{} COZULDU olarak kapatıldı", incidentId);
            });
        });

        // Hastane ve emniyet müdürlüklerinde doluluk +1
        if (state.baseFacilityId != null && state.teamType != TeamType.ITFAIYE) {
            facilityRepository.findById(state.baseFacilityId).ifPresent(f -> {
                f.setCurrentOccupancy(f.getCurrentOccupancy() + 1);
                Facility saved = facilityRepository.save(f);
                ws.convertAndSend("/topic/facilities", saved);
                log.info("Tesis doluluk güncellendi: {} → {}/{}", f.getName(), saved.getCurrentOccupancy(), saved.getTotalCapacity());
            });
        }

        sendRoute(state.teamId, null, false, false);
        simulations.remove(dispatchId);
        log.info("Ekip#{} merkeze döndü, dispatch#{} kapandı", state.teamId, dispatchId);
    }

    // --- WebSocket route mesajı ---

    public static class RouteUpdate {
        public final Long teamId;
        public final List<double[]> waypoints;
        public final boolean active;
        public final boolean returning;

        RouteUpdate(Long teamId, List<double[]> waypoints, boolean active, boolean returning) {
            this.teamId    = teamId;
            this.waypoints = waypoints;
            this.active    = active;
            this.returning = returning;
        }
    }

    private void sendRoute(Long teamId, List<double[]> waypoints, boolean active, boolean returning) {
        ws.convertAndSend("/topic/routes", new RouteUpdate(teamId, waypoints, active, returning));
    }
}
