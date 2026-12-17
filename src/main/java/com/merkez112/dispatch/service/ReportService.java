package com.merkez112.dispatch.service;

import com.merkez112.dispatch.dto.ReportSummary;
import com.merkez112.dispatch.dto.StatsResponse;
import com.merkez112.dispatch.entity.Dispatch;
import com.merkez112.dispatch.enums.IncidentStatus;
import com.merkez112.dispatch.enums.IncidentType;
import com.merkez112.dispatch.enums.Priority;
import com.merkez112.dispatch.enums.TeamStatus;
import com.merkez112.dispatch.enums.TeamType;
import com.merkez112.dispatch.repository.DispatchRepository;
import com.merkez112.dispatch.repository.IncidentRepository;
import com.merkez112.dispatch.repository.TeamRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {

    private final IncidentRepository incidentRepository;
    private final TeamRepository teamRepository;
    private final DispatchRepository dispatchRepository;

    public ReportService(IncidentRepository incidentRepository,
                         TeamRepository teamRepository,
                         DispatchRepository dispatchRepository) {
        this.incidentRepository = incidentRepository;
        this.teamRepository = teamRepository;
        this.dispatchRepository = dispatchRepository;
    }

    public ReportSummary getSummary() {
        ReportSummary summary = new ReportSummary();

        summary.setTotalIncidents(incidentRepository.count());
        summary.setPendingIncidents(incidentRepository.countByStatus(IncidentStatus.BEKLIYOR));
        summary.setActiveIncidents(incidentRepository.countByStatus(IncidentStatus.YONLENDIRILDI));
        summary.setResolvedIncidents(incidentRepository.countByStatus(IncidentStatus.COZULDU));

        summary.setAvailableTeams(teamRepository.countByStatus(TeamStatus.MUSAIT));
        long onDuty = teamRepository.count() - teamRepository.countByStatus(TeamStatus.MUSAIT);
        summary.setOnDutyTeams(onDuty);

        summary.setAvgResponseTimeMinutes(calculateAvgResponseTime());
        summary.setAvgArrivalTimeMinutes(calculateAvgArrivalTime());

        return summary;
    }

    public StatsResponse getStats() {
        StatsResponse stats = new StatsResponse();

        stats.setTotalIncidents(incidentRepository.count());
        stats.setPendingIncidents(incidentRepository.countByStatus(IncidentStatus.BEKLIYOR));
        stats.setActiveIncidents(incidentRepository.countByStatus(IncidentStatus.YONLENDIRILDI));
        stats.setResolvedIncidents(incidentRepository.countByStatus(IncidentStatus.COZULDU));
        stats.setAvailableTeams(teamRepository.countByStatus(TeamStatus.MUSAIT));
        stats.setOnDutyTeams(teamRepository.count() - teamRepository.countByStatus(TeamStatus.MUSAIT));

        stats.setAvgResponseTimeMinutes(calculateAvgResponseTime());
        stats.setAvgArrivalTimeMinutes(calculateAvgArrivalTime());
        stats.setAvgResolutionTimeMinutes(calculateAvgResolutionTime());

        Map<String, Long> byType = new LinkedHashMap<>();
        byType.put("SAGLIK",  incidentRepository.countByType(IncidentType.SAGLIK));
        byType.put("POLIS",   incidentRepository.countByType(IncidentType.POLIS));
        byType.put("ITFAIYE", incidentRepository.countByType(IncidentType.ITFAIYE));
        stats.setIncidentsByType(byType);

        Map<String, Long> byPriority = new LinkedHashMap<>();
        byPriority.put("KRITIK", incidentRepository.countByPriority(Priority.KRITIK));
        byPriority.put("YUKSEK", incidentRepository.countByPriority(Priority.YUKSEK));
        byPriority.put("NORMAL", incidentRepository.countByPriority(Priority.NORMAL));
        byPriority.put("DUSUK",  incidentRepository.countByPriority(Priority.DUSUK));
        stats.setIncidentsByPriority(byPriority);

        Map<String, Long> byTeamStatus = new LinkedHashMap<>();
        byTeamStatus.put("MUSAIT",          teamRepository.countByStatus(TeamStatus.MUSAIT));
        byTeamStatus.put("INTIKAL_EDIYOR",  teamRepository.countByStatus(TeamStatus.INTIKAL_EDIYOR));
        byTeamStatus.put("MUDAHALE_EDIYOR", teamRepository.countByStatus(TeamStatus.MUDAHALE_EDIYOR));
        byTeamStatus.put("MERKEZE_DONUYOR", teamRepository.countByStatus(TeamStatus.MERKEZE_DONUYOR));
        byTeamStatus.put("TESISE_GECIYOR",  teamRepository.countByStatus(TeamStatus.TESISE_GECIYOR));
        stats.setTeamsByStatus(byTeamStatus);

        Map<String, Long> byTeamType = new LinkedHashMap<>();
        byTeamType.put("AMBULANS", teamRepository.countByType(TeamType.AMBULANS));
        byTeamType.put("POLIS",    teamRepository.countByType(TeamType.POLIS));
        byTeamType.put("ITFAIYE",  teamRepository.countByType(TeamType.ITFAIYE));
        stats.setTeamsByType(byTeamType);

        return stats;
    }

    private double calculateAvgResponseTime() {
        List<Dispatch> allDispatches = dispatchRepository.findAll();
        return allDispatches.stream()
                .filter(d -> d.getDispatchedAt() != null && d.getIncident() != null
                        && d.getIncident().getCreatedAt() != null)
                .mapToLong(d -> Duration.between(d.getIncident().getCreatedAt(), d.getDispatchedAt()).toSeconds())
                .average()
                .orElse(0.0) / 60.0;
    }

    private double calculateAvgArrivalTime() {
        List<Dispatch> allDispatches = dispatchRepository.findAll();
        return allDispatches.stream()
                .filter(d -> d.getDispatchedAt() != null && d.getArrivedAtSceneAt() != null)
                .mapToLong(d -> Duration.between(d.getDispatchedAt(), d.getArrivedAtSceneAt()).toSeconds())
                .average()
                .orElse(0.0) / 60.0;
    }

    private double calculateAvgResolutionTime() {
        List<Dispatch> allDispatches = dispatchRepository.findAll();
        return allDispatches.stream()
                .filter(d -> d.getDispatchedAt() != null && d.getCompletedAt() != null)
                .mapToLong(d -> Duration.between(d.getDispatchedAt(), d.getCompletedAt()).toSeconds())
                .average()
                .orElse(0.0) / 60.0;
    }
}
