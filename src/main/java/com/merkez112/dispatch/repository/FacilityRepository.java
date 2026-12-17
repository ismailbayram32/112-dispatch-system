package com.merkez112.dispatch.repository;

import com.merkez112.dispatch.entity.Facility;
import com.merkez112.dispatch.enums.FacilityType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FacilityRepository extends JpaRepository<Facility, Long> {
    List<Facility> findByTypeAndActiveTrue(FacilityType type);
    List<Facility> findByActiveTrue();
}
