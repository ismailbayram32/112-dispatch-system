package com.merkez112.dispatch.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "dispatches")
public class Dispatch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "incident_id")
    private Incident incident;

    @ManyToOne
    @JoinColumn(name = "team_id")
    private Team assignedTeam;

    // Atama anında ekip kodunun snapshot'ı — ekip silinse bile geçmiş okunabilir
    private String assignedTeamCode;

    private LocalDateTime dispatchedAt;
    private LocalDateTime arrivedAtSceneAt;
    private LocalDateTime completedAt;
    
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public Incident getIncident() {
		return incident;
	}
	public void setIncident(Incident incident) {
		this.incident = incident;
	}
	public Team getAssignedTeam() {
		return assignedTeam;
	}
	public void setAssignedTeam(Team assignedTeam) {
		this.assignedTeam = assignedTeam;
	}
	public LocalDateTime getDispatchedAt() {
		return dispatchedAt;
	}
	public void setDispatchedAt(LocalDateTime dispatchedAt) {
		this.dispatchedAt = dispatchedAt;
	}
	public LocalDateTime getArrivedAtSceneAt() {
		return arrivedAtSceneAt;
	}
	public void setArrivedAtSceneAt(LocalDateTime arrivedAtSceneAt) {
		this.arrivedAtSceneAt = arrivedAtSceneAt;
	}
	public LocalDateTime getCompletedAt() {
		return completedAt;
	}
	public void setCompletedAt(LocalDateTime completedAt) {
		this.completedAt = completedAt;
	}
	public String getAssignedTeamCode() {
		return assignedTeamCode;
	}
	public void setAssignedTeamCode(String assignedTeamCode) {
		this.assignedTeamCode = assignedTeamCode;
	}
}