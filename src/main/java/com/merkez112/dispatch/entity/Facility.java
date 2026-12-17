package com.merkez112.dispatch.entity;

import com.merkez112.dispatch.enums.FacilityType;
import jakarta.persistence.*;

@Entity
@Table(name = "facilities")
public class Facility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private FacilityType type;

    @Embedded
    private Location location;

    private int totalCapacity;
    private int currentOccupancy;
    private boolean active = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public FacilityType getType() { return type; }
    public void setType(FacilityType type) { this.type = type; }

    public Location getLocation() { return location; }
    public void setLocation(Location location) { this.location = location; }

    public int getTotalCapacity() { return totalCapacity; }
    public void setTotalCapacity(int totalCapacity) { this.totalCapacity = totalCapacity; }

    public int getCurrentOccupancy() { return currentOccupancy; }
    public void setCurrentOccupancy(int currentOccupancy) { this.currentOccupancy = currentOccupancy; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public int getAvailableCapacity() { return totalCapacity - currentOccupancy; }

    public double getOccupancyRate() {
        if (totalCapacity == 0) return 0;
        return (double) currentOccupancy / totalCapacity * 100;
    }
}
