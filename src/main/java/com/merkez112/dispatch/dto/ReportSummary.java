package com.merkez112.dispatch.dto;

public class ReportSummary {
    private long totalIncidents;
    private long pendingIncidents;
    private long activeIncidents;
    private long resolvedIncidents;
    private long availableTeams;
    private long onDutyTeams;
    private double avgResponseTimeMinutes;
    private double avgArrivalTimeMinutes;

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
}
