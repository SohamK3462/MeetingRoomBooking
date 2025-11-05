package com.org.booking.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Building {
    private String buildingId;
    private String name;
    private String address;
    private List<ConferenceRoom> rooms;

    public Building(String buildingId, String name, String address) {
        this.buildingId = buildingId;
        this.name = name;
        this.address = address;
        this.rooms = new ArrayList<>();
    }

    public void addRoom(ConferenceRoom room) {
        if (room != null) {
            this.rooms.add(room);
            room.setBuilding(this);
        }
    }

    public void removeRoom(ConferenceRoom room) {
        this.rooms.remove(room);
    }

    // Getters and setters
    public String getBuildingId() { return buildingId; }
    public void setBuildingId(String buildingId) { this.buildingId = buildingId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public List<ConferenceRoom> getRooms() { return new ArrayList<>(rooms); }
    public void setRooms(List<ConferenceRoom> rooms) { this.rooms = rooms; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Building building = (Building) o;
        return Objects.equals(buildingId, building.buildingId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(buildingId);
    }

    @Override
    public String toString() {
        return "Building{" +
                "buildingId='" + buildingId + '\'' +
                ", name='" + name + '\'' +
                ", address='" + address + '\'' +
                ", roomCount=" + rooms.size() +
                '}';
    }
}
