package com.merkez112.dispatch.controller;

import com.merkez112.dispatch.entity.Dispatch;
import com.merkez112.dispatch.entity.Incident;
import com.merkez112.dispatch.enums.IncidentStatus;
import com.merkez112.dispatch.service.DispatchService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/dispatch")
public class DispatchController {

    private final DispatchService dispatchService;

    public DispatchController(DispatchService dispatchService) {
        this.dispatchService = dispatchService;
    }

    @GetMapping("/incidents")
    public ResponseEntity<List<Incident>> getAllIncidents() {
        return ResponseEntity.ok(dispatchService.getAllIncidents());
    }

    @GetMapping("/incidents/status/{status}")
    public ResponseEntity<List<Incident>> getIncidentsByStatus(@PathVariable IncidentStatus status) {
        return ResponseEntity.ok(dispatchService.getIncidentsByStatus(status));
    }

    @PostMapping("/incident")
    public ResponseEntity<Incident> createNewIncident(@RequestBody Incident incident) {
        return new ResponseEntity<>(dispatchService.createIncident(incident), HttpStatus.CREATED);
    }

    @PostMapping("/assign/{incidentId}")
    public ResponseEntity<?> autoAssignTeam(@PathVariable Long incidentId) {
        try {
            Dispatch dispatch = dispatchService.assignNearestTeam(incidentId);
            return ResponseEntity.ok(dispatch);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping("/complete/{dispatchId}")
    public ResponseEntity<Dispatch> completeOperation(@PathVariable Long dispatchId) {
        return ResponseEntity.ok(dispatchService.completeDispatch(dispatchId));
    }

    @GetMapping("/incident/{incidentId}")
    public ResponseEntity<?> getDispatchByIncident(@PathVariable Long incidentId) {
        return dispatchService.findByIncidentId(incidentId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }
}
