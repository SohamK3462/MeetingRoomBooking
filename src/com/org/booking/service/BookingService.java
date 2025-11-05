package com.org.booking.service;

import com.org.booking.entity.Building;
import com.org.booking.entity.ConferenceRoom;
import com.org.booking.entity.Reservation;
import com.org.booking.entity.User;
import com.org.booking.exception.ConferenceRoomBookingException;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

public class BookingService {
    private final Map<String, Building> buildings;
    private final Map<String, ConferenceRoom> rooms;
    private final Map<String, Reservation> reservations;
    private final Map<String, User> users;

    // Working hours constants
    private static final LocalTime WORK_START_TIME = LocalTime.of(9, 0);
    private static final LocalTime WORK_END_TIME = LocalTime.of(18, 0);

    public BookingService() {
        this.buildings = new HashMap<>();
        this.rooms = new HashMap<>();
        this.reservations = new HashMap<>();
        this.users = new HashMap<>();
    }

    // Building Management
    public void addBuilding(Building building) {
        buildings.put(building.getBuildingId(), building);
    }

    public Building getBuilding(String buildingId) {
        return buildings.get(buildingId);
    }

    // Room Management
    public void addRoom(ConferenceRoom room) {
        rooms.put(room.getRoomId(), room);
        if (room.getBuilding() != null) {
            room.getBuilding().addRoom(room);
        }
    }

    public ConferenceRoom getRoom(String roomId) {
        return rooms.get(roomId);
    }

    public List<ConferenceRoom> getAllRooms() {
        return new ArrayList<>(rooms.values());
    }

    // User Management
    public void addUser(User user) {
        users.put(user.getUserId(), user);
    }

    public User getUser(String userId) {
        return users.get(userId);
    }

    // Core Booking Operations
    public Reservation bookRoom(String userId, String roomId, LocalDateTime startTime,
                                LocalDateTime endTime, String purpose) throws ConferenceRoomBookingException {

        User user = users.get(userId);
        ConferenceRoom room = rooms.get(roomId);

        validateBookingRequest(user, room, startTime, endTime);

        String reservationId = generateReservationId();
        Reservation reservation = new Reservation(reservationId, user, room, startTime, endTime, purpose);
        reservations.put(reservationId, reservation);

        return reservation;
    }

    public List<ConferenceRoom> searchAvailableRooms(LocalDateTime startTime, LocalDateTime endTime,
                                                     int minCapacity, List<String> requiredEquipment) {
        return rooms.values().stream()
                .filter(room -> room.getCapacity() >= minCapacity)
                .filter(room -> hasRequiredEquipment(room, requiredEquipment))
                .filter(room -> isRoomAvailable(room, startTime, endTime))
                .collect(Collectors.toList());
    }

    public List<Reservation> getUserReservations(String userId) {
        return reservations.values().stream()
                .filter(reservation -> reservation.getUser().getUserId().equals(userId))
                .filter(Reservation::isActive)
                .collect(Collectors.toList());
    }

    public List<Reservation> getRoomReservations(String roomId) {
        return reservations.values().stream()
                .filter(reservation -> reservation.getRoom().getRoomId().equals(roomId))
                .filter(Reservation::isActive)
                .collect(Collectors.toList());
    }

    public void cancelReservation(String userId, String reservationId) throws ConferenceRoomBookingException {
        Reservation reservation = reservations.get(reservationId);

        if (reservation == null) {
            throw new ConferenceRoomBookingException("Reservation not found: " + reservationId);
        }

        if (!reservation.getUser().getUserId().equals(userId)) {
            throw new ConferenceRoomBookingException("Only the owner can cancel this reservation");
        }

        if (reservation.getStatus() == Reservation.ReservationStatus.CANCELLED) {
            throw new ConferenceRoomBookingException("Reservation is already cancelled");
        }

        reservation.cancel();
    }

    // Validation Methods
    private void validateBookingRequest(User user, ConferenceRoom room,
                                        LocalDateTime startTime, LocalDateTime endTime)
            throws ConferenceRoomBookingException {

        if (user == null) {
            throw new ConferenceRoomBookingException("User not found");
        }

        if (room == null) {
            throw new ConferenceRoomBookingException("Room not found");
        }

        if (startTime.isAfter(endTime) || startTime.isEqual(endTime)) {
            throw new ConferenceRoomBookingException("Start time must be before end time");
        }

        if (startTime.isBefore(LocalDateTime.now())) {
            throw new ConferenceRoomBookingException("Cannot book rooms in the past");
        }

        if (!isWithinWorkingHours(startTime, endTime)) {
            throw new ConferenceRoomBookingException("Bookings are only allowed between 9 AM and 6 PM");
        }

        if (!isRoomAvailable(room, startTime, endTime)) {
            throw new ConferenceRoomBookingException("Room is not available for the requested time slot");
        }
    }

    private boolean isWithinWorkingHours(LocalDateTime startTime, LocalDateTime endTime) {
        LocalTime startTimeOfDay = startTime.toLocalTime();
        LocalTime endTimeOfDay = endTime.toLocalTime();

        return !startTimeOfDay.isBefore(WORK_START_TIME) &&
                !endTimeOfDay.isAfter(WORK_END_TIME) &&
                !startTimeOfDay.isAfter(endTimeOfDay);
    }

    private boolean isRoomAvailable(ConferenceRoom room, LocalDateTime startTime, LocalDateTime endTime) {
        return reservations.values().stream()
                .filter(Reservation::isActive)
                .filter(reservation -> reservation.getRoom().equals(room))
                .noneMatch(reservation -> reservation.overlaps(startTime, endTime));
    }

    private boolean hasRequiredEquipment(ConferenceRoom room, List<String> requiredEquipment) {
        if (requiredEquipment == null || requiredEquipment.isEmpty()) {
            return true;
        }

        return requiredEquipment.stream()
                .allMatch(room::hasEquipment);
    }

    private String generateReservationId() {
        return "RES-" + System.currentTimeMillis() + "-" + (int)(Math.random() * 1000);
    }

    // Statistics and Reporting
    public Map<String, Integer> getBookingStatistics() {
        Map<String, Integer> stats = new HashMap<>();

        long totalReservations = reservations.size();
        long activeReservations = reservations.values().stream()
                .mapToLong(res -> res.isActive() ? 1 : 0)
                .sum();
        long cancelledReservations = totalReservations - activeReservations;

        stats.put("total", (int)totalReservations);
        stats.put("active", (int)activeReservations);
        stats.put("cancelled", (int)cancelledReservations);

        return stats;
    }

    public List<Reservation> getAllReservations() {
        return new ArrayList<>(reservations.values());
    }
}
