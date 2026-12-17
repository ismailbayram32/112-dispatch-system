package com.merkez112.dispatch.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.merkez112.dispatch.entity.Team;
import com.merkez112.dispatch.enums.TeamStatus;
import com.merkez112.dispatch.enums.TeamType;

@Repository
public interface TeamRepository extends JpaRepository<Team, Long> {
    // Statüsü müsait olan ve istenen tipteki ekipleri getir
    List<Team> findByStatusAndType(TeamStatus status, TeamType type);
    long countByStatus(TeamStatus status);
    long countByType(TeamType type);
}