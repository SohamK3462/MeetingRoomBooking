package com.org.booking.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ConferenceRoom {
    private String roomId;
    private String name;
    private int capacity;
    private int floor;
    private Building building;
    private List<Equipment> equipment;

    public ConferenceRoom(String roomId, String name, int capacity, int floor) {
        this.roomId = roomId;
        this.name = name;
        this.capacity = capacity;
        this.floor = floor;
        this.equipment = new ArrayList<>();
    }

    public void addEquipment(Equipment equipment) {
        if (equipment != null) {
            this.equipment.add(equipment);
        }
    }

    public void removeEquipment(Equipment equipment) {
        this.equipment.remove(equipment);
    }

    public boolean hasEquipment(String equipmentName) {
        return equipment.stream()
                .anyMatch(eq -> eq.getName().equalsIgnoreCase(equipmentName));
    }

    // Getters and setters
    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public int getFloor() { return floor; }
    public void setFloor(int floor) { this.floor = floor; }

    public Building getBuilding() { return building; }
    public void setBuilding(Building building) { this.building = building; }

    public List<Equipment> getEquipment() { return new ArrayList<>(equipment); }
    public void setEquipment(List<Equipment> equipment) { this.equipment = equipment; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ConferenceRoom that = (ConferenceRoom) o;
        return Objects.equals(roomId, that.roomId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(roomId);
    }

    @Override
    public String toString() {
        return "ConferenceRoom{" +
                "roomId='" + roomId + '\'' +
                ", name='" + name + '\'' +
                ", capacity=" + capacity +
                ", floor=" + floor +
                ", building=" + (building != null ? building.getName() : "null") +
                ", equipmentCount=" + equipment.size() +
                '}';
    }
}
