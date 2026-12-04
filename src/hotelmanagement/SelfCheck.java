package hotelmanagement;

import hotelmanagement.model.Booking;
import hotelmanagement.model.BookingStatus;
import hotelmanagement.model.Guest;
import hotelmanagement.model.Room;
import hotelmanagement.model.RoomStatus;
import hotelmanagement.service.BookingManager;
import hotelmanagement.service.Hotel;

import java.time.LocalDate;

// Quick check of the booking rules without opening the GUI.
// Run: java -cp out hotelmanagement.SelfCheck
public class SelfCheck {

    public static void main(String[] args) {

        Hotel hotel = new Hotel();
        BookingManager manager = new BookingManager(hotel);

        Room room = new Room("101", "Single", 15000);
        Guest guest = new Guest("G001", "Ada", "ada@example.com", "08012345678");
        hotel.addRoom(room);
        hotel.addGuest(guest);

        LocalDate today = LocalDate.now();

        // Cost and "booked today"
        Booking booking = manager.createBooking(
                room, guest, today, today.plusDays(2)
        );
        check(booking.getTotalCost() == 30000, "2 nights cost 30,000");
        check(hotel.isBookedOn(room, today), "room is booked today");
        check(!hotel.isBookedOn(room, today.plusDays(2)),
                "room is free on check-out day");

        // Rules that must reject
        rejects(() -> manager.createBooking(
                room, guest, today.plusDays(1), today.plusDays(3)
        ), "overlapping booking");
        rejects(() -> manager.createBooking(
                room, guest, today.minusDays(1), today.plusDays(1)
        ), "check-in in the past");
        rejects(() -> manager.createBooking(
                room, guest, today.plusDays(5), today.plusDays(5)
        ), "check-out not after check-in");
        rejects(() -> new Room("102", "Single", Double.NaN), "NaN rate");
        rejects(() -> new Room("102", "Single", Double.POSITIVE_INFINITY),
                "infinite rate");
        rejects(() -> new Room("102", "Single", 0), "zero rate");
        rejects(() -> new Room("102", "Single", 2e9), "rate above the limit");
        rejects(() -> new Room("<html>x", "Single", 100), "HTML room number");
        rejects(() -> new Guest("G9", "<html>x", "a@b.c", "08012345678"),
                "HTML guest name");

        // Back-to-back booking is allowed; cancelling frees the room
        manager.createBooking(
                room, guest, today.plusDays(2), today.plusDays(4)
        );
        manager.cancelBooking(booking);
        check(!hotel.isBookedOn(room, today), "cancelled booking frees room");
        rejects(() -> manager.cancelBooking(booking), "cancelling twice");

        // Check-in / check-out state lifecycle
        Room suite = new Room("301", "Suite", 75000);
        hotel.addRoom(suite);

        Booking future = manager.createBooking(
                suite, guest, today.plusDays(10), today.plusDays(12)
        );
        rejects(() -> manager.checkIn(future), "check-in before the date");

        Booking stay = manager.createBooking(
                suite, guest, today, today.plusDays(3)
        );
        rejects(() -> manager.checkOut(stay), "check-out before check-in");

        suite.setStatus(RoomStatus.MAINTENANCE);
        rejects(() -> manager.checkIn(stay), "check-in to maintenance room");
        suite.setStatus(RoomStatus.AVAILABLE);

        manager.checkIn(stay);
        check(stay.getStatus() == BookingStatus.CHECKED_IN, "booking checked in");
        check(suite.getStatus() == RoomStatus.BOOKED, "room is BOOKED");
        rejects(() -> manager.checkIn(stay), "checking in twice");
        rejects(() -> manager.cancelBooking(stay), "cancel after check-in");
        rejects(() -> suite.setStatus(RoomStatus.MAINTENANCE),
                "maintenance while occupied");

        manager.checkOut(stay);
        check(stay.getStatus() == BookingStatus.COMPLETED, "booking completed");
        check(suite.getStatus() == RoomStatus.AVAILABLE, "room is AVAILABLE");
        check(!hotel.isBookedOn(suite, today), "early check-out frees room");
        rejects(() -> manager.checkOut(stay), "checking out twice");

        // Deleting: blocked while a booking is active, allowed afterwards
        Booking active = manager.createBooking(
                suite, guest, today, today.plusDays(1)
        );
        rejects(() -> hotel.removeRoom(suite), "deleting a booked room");
        rejects(() -> hotel.removeGuest(guest), "deleting a booked guest");
        rejects(() -> hotel.removeBooking(active), "deleting active booking");

        manager.cancelBooking(active);
        manager.cancelBooking(future);
        hotel.removeBooking(active);
        hotel.removeRoom(suite);
        check(!hotel.getRooms().contains(suite), "room deleted");
        check(!hotel.getBookings().contains(active), "booking deleted");

        // IDs are not reused after a deletion
        String lastId = active.getBookingId();
        Booking next = manager.createBooking(
                room, guest, today.plusDays(20), today.plusDays(21)
        );
        check(!next.getBookingId().equals(lastId), "booking ID not reused");

        System.out.println("All checks passed.");
    }

    private static void check(boolean condition, String what) {
        if (!condition) {
            throw new AssertionError("FAILED: " + what);
        }
    }

    private static void rejects(Runnable action, String what) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("FAILED: should reject " + what);
    }
}
