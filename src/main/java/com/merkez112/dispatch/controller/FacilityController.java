package com.merkez112.dispatch.controller;

import com.merkez112.dispatch.entity.Facility;
import com.merkez112.dispatch.enums.FacilityType;
import com.merkez112.dispatch.service.FacilityService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/facilities")
public class FacilityController {

    private final FacilityService facilityService;

    public FacilityController(FacilityService facilityService) {
        this.facilityService = facilityService;
    }

    @GetMapping
    public ResponseEntity<List<Facility>> getAllFacilities() {
        return ResponseEntity.ok(facilityService.getAllActiveFacilities());
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Facility>> getFacilitiesByType(@PathVariable FacilityType type) {
        return ResponseEntity.ok(facilityService.getFacilitiesByType(type));
    }

    @PostMapping
    public ResponseEntity<Facility> createFacility(@RequestBody Facility facility) {
        return new ResponseEntity<>(facilityService.createFacility(facility), HttpStatus.CREATED);
    }

    @PatchMapping("/{id}/occupancy")
    public ResponseEntity<Facility> updateOccupancy(@PathVariable Long id,
                                                     @RequestBody Map<String, Integer> body) {
        int occupancy = body.get("occupancy");
        return ResponseEntity.ok(facilityService.updateOccupancy(id, occupancy));
    }
}
