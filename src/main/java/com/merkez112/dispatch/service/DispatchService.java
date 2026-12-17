package com.merkez112.dispatch.service;

import com.merkez112.dispatch.entity.Dispatch;
import com.merkez112.dispatch.entity.Incident;
import com.merkez112.dispatch.entity.Location;
import com.merkez112.dispatch.entity.Team;
import com.merkez112.dispatch.enums.IncidentStatus;
import com.merkez112.dispatch.enums.IncidentType;
import com.merkez112.dispatch.enums.TeamStatus;
import com.merkez112.dispatch.enums.TeamType;
import com.merkez112.dispatch.repository.DispatchRepository;
import com.merkez112.dispatch.repository.IncidentRepository;
import com.merkez112.dispatch.repository.TeamRepository;
import com.merkez112.dispatch.util.KvkkMaskUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class DispatchService {

    private static final Logger log = LoggerFactory.getLogger(DispatchService.class);

    private final IncidentRepository incidentRepository;
    private final TeamRepository teamRepository;
    private final DispatchRepository dispatchRepository;
    private final MapService mapService;
    private final RouteSimulationService simulationService;
    private final SimpMessagingTemplate messagingTemplate;

    public DispatchService(IncidentRepository incidentRepository,
                           TeamRepository teamRepository,
                           DispatchRepository dispatchRepository,
                           MapService mapService,
                           RouteSimulationService simulationService,
                           SimpMessagingTemplate messagingTemplate) {
        this.incidentRepository = incidentRepository;
        this.teamRepository = teamRepository;
        this.dispatchRepository = dispatchRepository;
        this.mapService = mapService;
        this.simulationService = simulationService;
        this.messagingTemplate = messagingTemplate;
    }

    @Transactional
    public Incident createIncident(Incident incident) {
        incident.setCreatedAt(LocalDateTime.now());
        incident.setStatus(IncidentStatus.BEKLIYOR);
        Incident saved = incidentRepository.save(incident);
        log.info("Yeni ihbar oluşturuldu: #{} - Arayan: {} ({})",
                saved.getId(),
                KvkkMaskUtils.maskName(saved.getCallerName()),
                KvkkMaskUtils.maskPhone(saved.getCallerPhone()));
        messagingTemplate.convertAndSend("/topic/incidents", saved);
        return saved;
    }

    @Transactional
    public Dispatch assignNearestTeam(Long incidentId) {
        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new RuntimeException("Vaka bulunamadı: #" + incidentId));

        if (incident.getStatus() != IncidentStatus.BEKLIYOR) {
            throw new RuntimeException("Bu vaka zaten yönlendirilmiş veya kapanmış.");
        }

        TeamType requiredTeamType = determineRequiredTeam(incident.getType());
        List<Team> availableTeams = teamRepository.findByStatusAndType(TeamStatus.MUSAIT, requiredTeamType);

        if (availableTeams.isEmpty()) {
            throw new RuntimeException("Şu an müsait " + requiredTeamType + " ekibi bulunmamaktadır!");
        }

        Team nearestTeam = availableTeams.stream()
                .min(Comparator.comparingDouble(team ->
                        haversineKm(incident.getLocation(), team.getLastKnownLocation())))
                .orElseThrow(() -> new RuntimeException("Mesafe hesaplama hatası!"));

        nearestTeam.setStatus(TeamStatus.INTIKAL_EDIYOR);
        teamRepository.save(nearestTeam);

        incident.setStatus(IncidentStatus.YONLENDIRILDI);
        incidentRepository.save(incident);

        Dispatch dispatch = new Dispatch();
        dispatch.setIncident(incident);
        dispatch.setAssignedTeam(nearestTeam);
        dispatch.setAssignedTeamCode(nearestTeam.getTeamCode());
        dispatch.setDispatchedAt(LocalDateTime.now());
        Dispatch saved = dispatchRepository.save(dispatch);

        log.info("{} kodlu ekip #{} numaralı vakaya yönlendirildi.", nearestTeam.getTeamCode(), incident.getId());
        messagingTemplate.convertAndSend("/topic/incidents", incident);
        messagingTemplate.convertAndSend("/topic/teams", nearestTeam);
        messagingTemplate.convertAndSend("/topic/dispatch", saved);

        // Transaction commit olduktan SONRA async olarak rota al ve simülasyonu başlat.
        // Commit öncesi başlatılırsa ekibin INTIKAL_EDIYOR durumu diğer tx'lere görünmez
        // ve aynı ekip birden fazla vakaya atanabilir (oscillation'ın ana nedeni).
        final Team teamSnap = nearestTeam;
        final Incident incSnap = incident;
        final Dispatch dispSnap = saved;
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                CompletableFuture.runAsync(() -> {
                    try {
                        List<double[]> waypoints = mapService.getRouteWaypoints(
                                teamSnap.getLastKnownLocation(), incSnap.getLocation());
                        simulationService.start(teamSnap, incSnap, dispSnap, waypoints);
                    } catch (Exception e) {
                        log.error("Simülasyon başlatılamadı: {}", e.getMessage());
                    }
                });
            }
        });

        return saved;
    }

    @Transactional
    public Team updateTeamStatus(Long teamId, TeamStatus newStatus) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Ekip bulunamadı: #" + teamId));
        team.setStatus(newStatus);
        Team saved = teamRepository.save(team);

        if (newStatus == TeamStatus.MUSAIT) {
            Dispatch activeDispatch = dispatchRepository.findActiveByTeamId(teamId);
            if (activeDispatch != null) {
                activeDispatch.setCompletedAt(LocalDateTime.now());
                Incident incident = activeDispatch.getIncident();
                incident.setStatus(IncidentStatus.COZULDU);
                incidentRepository.save(incident);
                dispatchRepository.save(activeDispatch);
                messagingTemplate.convertAndSend("/topic/incidents", incident);
            }
        }

        messagingTemplate.convertAndSend("/topic/teams", saved);
        log.info("Ekip #{} durumu güncellendi: {}", teamId, newStatus);
        return saved;
    }

    @Transactional
    public Dispatch completeDispatch(Long dispatchId) {
        simulationService.stop(dispatchId); // aktif simülasyonu durdur

        Dispatch dispatch = dispatchRepository.findById(dispatchId)
                .orElseThrow(() -> new RuntimeException("Yönlendirme kaydı bulunamadı: #" + dispatchId));

        dispatch.setCompletedAt(LocalDateTime.now());

        Team team = dispatch.getAssignedTeam();
        team.setStatus(TeamStatus.MUSAIT);
        teamRepository.save(team);

        Incident incident = dispatch.getIncident();
        incident.setStatus(IncidentStatus.COZULDU);
        incidentRepository.save(incident);

        Dispatch saved = dispatchRepository.save(dispatch);
        messagingTemplate.convertAndSend("/topic/incidents", incident);
        messagingTemplate.convertAndSend("/topic/teams", team);
        return saved;
    }

    public java.util.Optional<Dispatch> findByIncidentId(Long incidentId) {
        return dispatchRepository.findByIncidentId(incidentId);
    }

    public List<Incident> getAllIncidents() {
        return incidentRepository.findAll();
    }

    public List<Incident> getIncidentsByStatus(IncidentStatus status) {
        return incidentRepository.findByStatus(status);
    }

    private TeamType determineRequiredTeam(IncidentType incidentType) {
        return switch (incidentType) {
            case SAGLIK -> TeamType.AMBULANS;
            case POLIS -> TeamType.POLIS;
            case ITFAIYE -> TeamType.ITFAIYE;
            default -> TeamType.POLIS;
        };
    }

    private double haversineKm(Location a, Location b) {
        final double R = 6371.0;
        double dLat = Math.toRadians(b.getLatitude() - a.getLatitude());
        double dLon = Math.toRadians(b.getLongitude() - a.getLongitude());
        double sinLat = Math.sin(dLat / 2);
        double sinLon = Math.sin(dLon / 2);
        double chord = sinLat * sinLat
                + Math.cos(Math.toRadians(a.getLatitude()))
                * Math.cos(Math.toRadians(b.getLatitude()))
                * sinLon * sinLon;
        return R * 2 * Math.asin(Math.sqrt(chord));
    }
}
