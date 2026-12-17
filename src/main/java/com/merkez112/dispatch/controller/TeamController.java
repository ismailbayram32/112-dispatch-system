package com.merkez112.dispatch.controller;

import com.merkez112.dispatch.dto.TeamStatusUpdateRequest;
import com.merkez112.dispatch.entity.Location;
import com.merkez112.dispatch.entity.Team;
import com.merkez112.dispatch.enums.TeamStatus;
import com.merkez112.dispatch.repository.TeamRepository;
import com.merkez112.dispatch.service.DispatchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/teams")
public class TeamController {

    private final TeamRepository teamRepository;
    private final DispatchService dispatchService;

    public TeamController(TeamRepository teamRepository, DispatchService dispatchService) {
        this.teamRepository = teamRepository;
        this.dispatchService = dispatchService;
    }

    @GetMapping
    public ResponseEntity<List<Team>> getAllTeams() {
        return ResponseEntity.ok(teamRepository.findAll());
    }

    @PostMapping
    public ResponseEntity<Team> addTeam(@RequestBody Team team) {
        team.setStatus(TeamStatus.MUSAIT);
        return ResponseEntity.ok(teamRepository.save(team));
    }

    @PatchMapping("/{teamId}/status")
    public ResponseEntity<Team> updateTeamStatus(@PathVariable Long teamId,
                                                  @RequestBody TeamStatusUpdateRequest request) {
        return ResponseEntity.ok(dispatchService.updateTeamStatus(teamId, request.getStatus()));
    }

    @PatchMapping("/{teamId}/location")
    public ResponseEntity<Team> updateTeamLocation(@PathVariable Long teamId,
                                                    @RequestBody Location newLocation) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Ekip bulunamadı!"));
        team.setLastKnownLocation(newLocation);
        return ResponseEntity.ok(teamRepository.save(team));
    }
}
