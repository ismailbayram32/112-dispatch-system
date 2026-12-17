package com.merkez112.dispatch.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.merkez112.dispatch.entity.Dispatch;

@Repository
public interface DispatchRepository extends JpaRepository<Dispatch, Long> {
    Optional<Dispatch> findByIncidentId(Long incidentId);

    @Query("SELECT d FROM Dispatch d WHERE d.assignedTeam.id = :teamId AND d.completedAt IS NULL")
    Dispatch findActiveByTeamId(@Param("teamId") Long teamId);

    @Modifying
    @Transactional
    @Query("UPDATE Dispatch d SET d.assignedTeam = null WHERE d.assignedTeam IS NOT NULL")
    void detachAllTeams();
}