package com.merkez112.dispatch.dto;

import java.util.Map;

public class StatsResponse {
    private long totalIncidents;
    private long pendingIncidents;
    private long activeIncidents;
    private long resolvedIncidents;
    private long availableTeams;
    private long onDutyTeams;
    private double avgResponseTimeMinutes;
    private double avgArrivalTimeMinutes;
    private double avgResolutionTimeMinutes;
    private Map<String, Long> incidentsByType;
    private Map<String, Long> incidentsByPriority;
    private Map<String, Long> teamsByStatus;
    private Map<String, Long> teamsByType;

    public long getTotalIncidents() { return totalIncidents; }
    public void setTotalIncidents(long totalIncidents) { this.totalIncidents = totalIncidents; }
    public long getPendingIncidents() { return pendingIncidents; }
    public void setPendingIncidents(long pendingIncidents) { this.pendingIncidents = pendingIncidents; }
    public long getActiveIncidents() { return activeIncidents; }
    public void setActiveIncidents(long activeIncidents) { this.activeIncidents = activeIncidents; }
    public long getResolvedIncidents() { return resolvedIncidents; }
    public void setResolvedIncidents(long resolvedIncidents) { this.resolvedIncidents = resolvedIncidents; }
    public long getAvailableTeams() { return availableTeams; }
    public void setAvailableTeams(long availableTeams) { this.availableTeams = availableTeams; }
    public long getOnDutyTeams() { return onDutyTeams; }
    public void setOnDutyTeams(long onDutyTeams) { this.onDutyTeams = onDutyTeams; }
    public double getAvgResponseTimeMinutes() { return avgResponseTimeMinutes; }
    public void setAvgResponseTimeMinutes(double avgResponseTimeMinutes) { this.avgResponseTimeMinutes = avgResponseTimeMinutes; }
    public double getAvgArrivalTimeMinutes() { return avgArrivalTimeMinutes; }
    public void setAvgArrivalTimeMinutes(double avgArrivalTimeMinutes) { this.avgArrivalTimeMinutes = avgArrivalTimeMinutes; }
    public double getAvgResolutionTimeMinutes() { return avgResolutionTimeMinutes; }
    public void setAvgResolutionTimeMinutes(double avgResolutionTimeMinutes) { this.avgResolutionTimeMinutes = avgResolutionTimeMinutes; }
    public Map<String, Long> getIncidentsByType() { return incidentsByType; }
    public void setIncidentsByType(Map<String, Long> incidentsByType) { this.incidentsByType = incidentsByType; }
    public Map<String, Long> getIncidentsByPriority() { return incidentsByPriority; }
    public void setIncidentsByPriority(Map<String, Long> incidentsByPriority) { this.incidentsByPriority = incidentsByPriority; }
    public Map<String, Long> getTeamsByStatus() { return teamsByStatus; }
    public void setTeamsByStatus(Map<String, Long> teamsByStatus) { this.teamsByStatus = teamsByStatus; }
    public Map<String, Long> getTeamsByType() { return teamsByType; }
    public void setTeamsByType(Map<String, Long> teamsByType) { this.teamsByType = teamsByType; }
}
