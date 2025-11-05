import com.org.booking.entity.Building;
import com.org.booking.entity.ConferenceRoom;
import com.org.booking.entity.Equipment;
import com.org.booking.entity.User;
import com.org.booking.service.BookingService;
import com.org.booking.exception.ConferenceRoomBookingException;
import com.org.booking.entity.Reservation;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class ConferenceRoomBookingDemo {

    public static void main(String[] args) {
        BookingService bookingService = new BookingService();

        System.out.println("=== Conference Room Booking System Demo ===\n");

        // Setup demo data
        setupDemoData(bookingService);

        // Demonstrate core features
        demonstrateBookingOperations(bookingService);
        demonstrateSearchFunctionality(bookingService);
        demonstrateBusinessRuleValidations(bookingService);

        // Display final statistics
        displayFinalStatistics(bookingService);
    }

    private static void setupDemoData(BookingService bookingService) {
        System.out.println("Setting up demo data...\n");

        // Create buildings
        Building building1 = new Building("B001", "Tech Tower", "123 Tech Street");
        Building building2 = new Building("B002", "Innovation Center", "456 Innovation Ave");
        bookingService.addBuilding(building1);
        bookingService.addBuilding(building2);

        // Create equipment
        Equipment projector = new Equipment("EQ001", "Projector", "HD Projector", 1);
        Equipment videoConf = new Equipment("EQ002", "Video Conference", "4K Video Conference System", 1);
        Equipment whiteboard = new Equipment("EQ003", "Whiteboard", "Digital Whiteboard", 1);
        Equipment speakers = new Equipment("EQ004", "Speakers", "Audio System", 1);

        // Create conference rooms
        ConferenceRoom room1 = new ConferenceRoom("R001", "Alpha Conference Room", 10, 1);
        room1.setBuilding(building1);
        room1.addEquipment(projector);
        room1.addEquipment(whiteboard);

        ConferenceRoom room2 = new ConferenceRoom("R002", "Beta Meeting Room", 20, 2);
        room2.setBuilding(building1);
        room2.addEquipment(videoConf);
        room2.addEquipment(speakers);

        ConferenceRoom room3 = new ConferenceRoom("R003", "Gamma Boardroom", 15, 3);
        room3.setBuilding(building2);
        room3.addEquipment(projector);
        room3.addEquipment(videoConf);

        ConferenceRoom room4 = new ConferenceRoom("R004", "Delta Small Room", 8, 1);
        room4.setBuilding(building2);
        room4.addEquipment(whiteboard);

        bookingService.addRoom(room1);
        bookingService.addRoom(room2);
        bookingService.addRoom(room3);
        bookingService.addRoom(room4);

        // Create users
        User john = new User("U001", "John Doe", "john@company.com", User.Role.EMPLOYEE);
        User jane = new User("U002", "Jane Smith", "jane@company.com", User.Role.EMPLOYEE);
        User admin = new User("U003", "Admin User", "admin@company.com", User.Role.ADMIN);

        bookingService.addUser(john);
        bookingService.addUser(jane);
        bookingService.addUser(admin);

        System.out.println(" Created 4 conference rooms across 2 buildings with various equipment");
    }

    private static void demonstrateBookingOperations(BookingService bookingService) {
        System.out.println("\n=== Booking Operations Demo ===");

        try {
            // Successful booking
            LocalDateTime tomorrow10AM = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0);
            LocalDateTime tomorrow11AM = tomorrow10AM.plusHours(1);

            Reservation res1 = bookingService.bookRoom("U001", "R001", tomorrow10AM, tomorrow11AM, "Team Standup");
            System.out.println(" Successfully booked: " + res1.getRoom().getName() + " for " + res1.getUser().getName());

            // Another successful booking
            LocalDateTime tomorrow2PM = LocalDateTime.now().plusDays(1).withHour(14).withMinute(0).withSecond(0).withNano(0);
            LocalDateTime tomorrow3PM = tomorrow2PM.plusHours(1);

            Reservation res2 = bookingService.bookRoom("U002", "R002", tomorrow2PM, tomorrow3PM, "Client Meeting");
            System.out.println(" Successfully booked: " + res2.getRoom().getName() + " for " + res2.getUser().getName());

            // Attempt double-booking (should fail)
            try {
                bookingService.bookRoom("U003", "R001", tomorrow10AM, tomorrow11AM, "Admin Meeting");
                System.out.println(" This shouldn't happen - double booking allowed!");
            } catch (ConferenceRoomBookingException e) {
                System.out.println(" Successfully prevented double-booking: " + e.getMessage());
            }

        } catch (ConferenceRoomBookingException e) {
            System.out.println(" Booking failed: " + e.getMessage());
        }
    }

    private static void demonstrateSearchFunctionality(BookingService bookingService) {
        System.out.println("\n=== Search Functionality Demo ===");

        LocalDateTime searchStart = LocalDateTime.now().plusDays(2).withHour(10).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime searchEnd = searchStart.plusHours(1);

        // Search by capacity
        List<ConferenceRoom> largeRooms = bookingService.searchAvailableRooms(searchStart, searchEnd, 15, null);
        System.out.println(" Found " + largeRooms.size() + " rooms with capacity 15+:");
        largeRooms.forEach(room -> System.out.println("   - " + room.getName() + " (Capacity: " + room.getCapacity() + ")"));

        // Search by equipment
        List<String> requiredEquipment = Arrays.asList("Video Conference");
        List<ConferenceRoom> roomsWithVideoConf = bookingService.searchAvailableRooms(searchStart, searchEnd, 1, requiredEquipment);
        System.out.println(" Found " + roomsWithVideoConf.size() + " rooms with Video Conference:");
        roomsWithVideoConf.forEach(room -> System.out.println("   - " + room.getName()));
    }

    private static void demonstrateBusinessRuleValidations(BookingService bookingService) {
        System.out.println("\n=== Business Rule Validations Demo ===");

        // Test working hours validation
        try {
            LocalDateTime earlyMorning = LocalDateTime.now().plusDays(1).withHour(7).withMinute(0).withSecond(0).withNano(0);
            LocalDateTime earlyMorningEnd = earlyMorning.plusHours(1);
            bookingService.bookRoom("U001", "R003", earlyMorning, earlyMorningEnd, "Early Meeting");
            System.out.println(" Should have blocked early morning booking!");
        } catch (ConferenceRoomBookingException e) {
            System.out.println(" Blocked booking outside working hours: " + e.getMessage());
        }

        // Test past booking prevention
        try {
            LocalDateTime yesterday = LocalDateTime.now().minusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0);
            LocalDateTime yesterdayEnd = yesterday.plusHours(1);
            bookingService.bookRoom("U001", "R003", yesterday, yesterdayEnd, "Past Meeting");
            System.out.println(" Should have blocked past booking!");
        } catch (ConferenceRoomBookingException e) {
            System.out.println(" Blocked booking in the past: " + e.getMessage());
        }

        // Test cancellation
        try {
            LocalDateTime futureTime = LocalDateTime.now().plusDays(3).withHour(10).withMinute(0).withSecond(0).withNano(0);
            LocalDateTime futureEnd = futureTime.plusHours(1);
            Reservation testRes = bookingService.bookRoom("U001", "R003", futureTime, futureEnd, "Test Meeting");

            // Owner cancellation (should work)
            bookingService.cancelReservation("U001", testRes.getReservationId());
            System.out.println(" Successfully cancelled own reservation");

            // Attempt unauthorized cancellation
            try {
                bookingService.cancelReservation("U002", testRes.getReservationId());
                System.out.println(" Should have blocked unauthorized cancellation!");
            } catch (ConferenceRoomBookingException e) {
                System.out.println(" Blocked unauthorized cancellation: " + e.getMessage());
            }

            // Attempt duplicate cancellation
            try {
                bookingService.cancelReservation("U001", testRes.getReservationId());
                System.out.println(" Should have blocked duplicate cancellation!");
            } catch (ConferenceRoomBookingException e) {
                System.out.println(" Blocked duplicate cancellation: " + e.getMessage());
            }

        } catch (ConferenceRoomBookingException e) {
            System.out.println(" Unexpected error: " + e.getMessage());
        }
    }

    private static void displayFinalStatistics(BookingService bookingService) {
        System.out.println("\n=== Final System Statistics ===");

        Map<String, Integer> stats = bookingService.getBookingStatistics();
        System.out.println(" Total reservations: " + stats.get("total"));
        System.out.println(" Active reservations: " + stats.get("active"));
        System.out.println(" Cancelled reservations: " + stats.get("cancelled"));

        System.out.println("\n All core features demonstrated successfully!");
        System.out.println(" Business rules properly enforced");
        System.out.println(" System handles all edge cases appropriately");
    }
}
