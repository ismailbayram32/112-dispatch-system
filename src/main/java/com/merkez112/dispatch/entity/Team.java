package com.merkez112.dispatch.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.merkez112.dispatch.enums.TeamStatus;
import com.merkez112.dispatch.enums.TeamType;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "teams")
public class Team {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String teamCode;

    @Enumerated(EnumType.STRING)
    private TeamType type;

    @Enumerated(EnumType.STRING)
    private TeamStatus status = TeamStatus.MUSAIT;

    @Embedded
    private Location lastKnownLocation;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "base_facility_id")
    private Facility baseFacility;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTeamCode() {
		return teamCode;
	}

	public void setTeamCode(String teamCode) {
		this.teamCode = teamCode;
	}

	public TeamType getType() {
		return type;
	}

	public void setType(TeamType type) {
		this.type = type;
	}

	public TeamStatus getStatus() {
		return status;
	}

	public void setStatus(TeamStatus status) {
		this.status = status;
	}

	public Location getLastKnownLocation() {
		return lastKnownLocation;
	}

	public void setLastKnownLocation(Location lastKnownLocation) {
		this.lastKnownLocation = lastKnownLocation;
	}

	public Facility getBaseFacility() {
		return baseFacility;
	}

	public void setBaseFacility(Facility baseFacility) {
		this.baseFacility = baseFacility;
	}
}