package com.merkez112.dispatch.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.merkez112.dispatch.entity.Incident;
import com.merkez112.dispatch.enums.IncidentStatus;
import com.merkez112.dispatch.enums.IncidentType;
import com.merkez112.dispatch.enums.Priority;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, Long> {
    List<Incident> findByStatus(IncidentStatus status);
    long countByStatus(IncidentStatus status);
    long countByType(IncidentType type);
    long countByPriority(Priority priority);
}