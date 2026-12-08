package hotelmanagement;

import hotelmanagement.model.Booking;
import hotelmanagement.model.BookingStatus;
import hotelmanagement.model.Guest;
import hotelmanagement.model.Room;
import hotelmanagement.model.RoomStatus;
import hotelmanagement.model.RoomType;
import hotelmanagement.service.BookingManager;
import hotelmanagement.service.Hotel;
import hotelmanagement.util.DateValidator;

import java.time.LocalDate;

// Quick check of the booking rules without opening the GUI.
// Run: java -cp out hotelmanagement.SelfCheck
public class SelfCheck {

    public static void main(String[] args) {

        Hotel hotel = new Hotel();
        BookingManager manager = new BookingManager(hotel);

        Room room = new Room("101", RoomType.SINGLE, 15000);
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
        rejects(() -> new Room("102", RoomType.SINGLE, Double.NaN), "NaN rate");
        rejects(() -> new Room("102", RoomType.SINGLE, Double.POSITIVE_INFINITY),
                "infinite rate");
        rejects(() -> new Room("102", RoomType.SINGLE, 0), "zero rate");
        rejects(() -> new Room("102", RoomType.SINGLE, 2e9), "rate above the limit");
        rejects(() -> new Room("<html>x", RoomType.SINGLE, 100), "HTML room number");
        rejects(() -> new Guest("G9", "<html>x", "a@b.c", "08012345678"),
                "HTML guest name");

        rejects(() -> manager.createBooking(
                room, guest, today.plusDays(40), today.plusDays(80)
        ), "stay longer than the maximum");
        rejects(() -> new Guest("G9", "Ada", "not-an-email", "08012345678"),
                "invalid email");
        rejects(() -> new Guest("G9", "Ada", "a@b.c", "12ab"),
                "invalid phone");
        rejects(() -> hotel.addRoom(new Room("101", RoomType.DOUBLE, 100)),
                "duplicate room number");
        rejects(() -> hotel.addGuest(
                new Guest("G001", "Bola", "b@b.c", "08012345678")
        ), "duplicate guest ID");

        // Each date problem has its own message
        check(messageOf(() -> DateValidator.validateBookingDates(
                today.minusDays(1), today.plusDays(1), today
        )).contains("past"), "past check-in message");
        check(messageOf(() -> DateValidator.validateBookingDates(
                today, today, today
        )).contains("after"), "check-out order message");

        // A reserved room shows as BOOKED and cannot go under maintenance
        check(hotel.getStatusOn(room, today) == RoomStatus.BOOKED,
                "reserved room shows BOOKED");
        check(hotel.getStatusOn(room, today.plusDays(2))
                == RoomStatus.AVAILABLE, "room shows AVAILABLE after stay");
        rejects(() -> hotel.setRoomStatus(room, RoomStatus.MAINTENANCE),
                "maintenance on a reserved room");
        rejects(() -> hotel.setRoomStatus(room, RoomStatus.AVAILABLE),
                "marking a reserved room available");
        rejects(() -> hotel.setRoomStatus(room, RoomStatus.BOOKED),
                "marking a room BOOKED by hand");

        // Back-to-back booking is allowed; cancelling frees the room
        manager.createBooking(
                room, guest, today.plusDays(2), today.plusDays(4)
        );
        manager.cancelBooking(booking);
        check(!hotel.isBookedOn(room, today), "cancelled booking frees room");
        rejects(() -> manager.cancelBooking(booking), "cancelling twice");
        rejects(booking::checkIn, "checking in a cancelled booking");

        // Check-in / check-out state lifecycle
        Room suite = new Room("301", RoomType.SUITE, 75000);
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
        check(stay.getNumberOfNights() == 1 && stay.getTotalCost() == 75000,
                "early check-out charges nights stayed");
        rejects(stay::cancel, "cancelling a completed booking");
        rejects(stay::checkIn, "re-opening a completed booking");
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

        // Maintenance through the hotel, once nothing is booked
        Room spare = new Room("401", RoomType.DOUBLE, 25000);
        hotel.addRoom(spare);
        hotel.setRoomStatus(spare, RoomStatus.MAINTENANCE);
        check(hotel.getStatusOn(spare, today) == RoomStatus.MAINTENANCE,
                "room shows MAINTENANCE");
        rejects(() -> manager.createBooking(
                spare, guest, today, today.plusDays(1)
        ), "booking a room under maintenance");
        hotel.setRoomStatus(spare, RoomStatus.AVAILABLE);

        // A no-show stops holding its room once the stay has passed
        Booking noShow = manager.createBooking(
                spare, guest, today, today.plusDays(1)
        );
        check(hotel.cancelNoShows(today) == 0, "current booking is kept");
        check(hotel.cancelNoShows(today.plusDays(1)) == 1,
                "no-show is cancelled");
        check(noShow.getStatus() == BookingStatus.CANCELLED,
                "no-show booking is CANCELLED");
        hotel.removeRoom(spare);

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

    private static String messageOf(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException ex) {
            return ex.getMessage();
        }
        throw new AssertionError("FAILED: expected a rejection");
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
