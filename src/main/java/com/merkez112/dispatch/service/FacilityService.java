package com.merkez112.dispatch.service;

import com.merkez112.dispatch.entity.Facility;
import com.merkez112.dispatch.enums.FacilityType;
import com.merkez112.dispatch.repository.FacilityRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FacilityService {

    private final FacilityRepository facilityRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public FacilityService(FacilityRepository facilityRepository, SimpMessagingTemplate messagingTemplate) {
        this.facilityRepository = facilityRepository;
        this.messagingTemplate = messagingTemplate;
    }

    public List<Facility> getAllActiveFacilities() {
        return facilityRepository.findAll();
    }

    public List<Facility> getFacilitiesByType(FacilityType type) {
        return facilityRepository.findByTypeAndActiveTrue(type);
    }

    public Facility createFacility(Facility facility) {
        return facilityRepository.save(facility);
    }

    @Transactional
    public Facility updateOccupancy(Long facilityId, int newOccupancy) {
        Facility facility = facilityRepository.findById(facilityId)
                .orElseThrow(() -> new RuntimeException("Tesis bulunamadı!"));

        if (newOccupancy < 0 || newOccupancy > facility.getTotalCapacity()) {
            throw new RuntimeException("Geçersiz doluluk değeri!");
        }

        facility.setCurrentOccupancy(newOccupancy);
        Facility saved = facilityRepository.save(facility);
        messagingTemplate.convertAndSend("/topic/facilities", saved);
        return saved;
    }

    public Facility getFacilityById(Long id) {
        return facilityRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tesis bulunamadı!"));
    }
}
