
package hotelmanagement.service;

import hotelmanagement.model.Room;
import hotelmanagement.model.Guest;
import hotelmanagement.model.Booking;
import hotelmanagement.model.BookingStatus;

import java.time.LocalDate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Hotel {

    private final List<Room> rooms = new ArrayList<>();
    private final List<Guest> guests = new ArrayList<>();
    private final List<Booking> bookings = new ArrayList<>();

    private int guestCounter = 0;
    private int bookingCounter = 0;

    // Add a room
    public void addRoom(Room room) {
        rooms.add(room);
    }

    // Add a guest
    public void addGuest(Guest guest) {
        guests.add(guest);
        guestCounter++;
    }

    // Add a booking
    public void addBooking(Booking booking) {
        bookings.add(booking);
        bookingCounter++;
    }

    // The ID the next guest/booking should use. The counters only move
    // forward (when one is added), so an ID is never reused after a deletion
    public String nextGuestId() {
        return String.format("G%03d", guestCounter + 1);
    }

    public String nextBookingId() {
        return String.format("B%03d", bookingCounter + 1);
    }

    // Remove a room, unless a guest still has an active booking for it
    public void removeRoom(Room room) {
        for (Booking booking : bookings) {
            if (isActive(booking) && booking.getRoom().equals(room)) {
                throw new IllegalArgumentException(
                        "This room has an active booking (" +
                                booking.getBookingId() +
                                "). Cancel or check it out first."
                );
            }
        }
        rooms.remove(room);
    }

    // Remove a guest, unless they still have an active booking
    public void removeGuest(Guest guest) {
        for (Booking booking : bookings) {
            if (isActive(booking) && booking.getGuest().equals(guest)) {
                throw new IllegalArgumentException(
                        "This guest has an active booking (" +
                                booking.getBookingId() +
                                "). Cancel or check it out first."
                );
            }
        }
        guests.remove(guest);
    }

    // Remove a booking record; only finished bookings can be deleted
    public void removeBooking(Booking booking) {
        if (isActive(booking)) {
            throw new IllegalArgumentException(
                    "Cancel or check out this booking before deleting it."
            );
        }
        bookings.remove(booking);
    }

    // Confirmed and checked-in bookings still hold their room
    private static boolean isActive(Booking booking) {
        return booking.getStatus() == BookingStatus.CONFIRMED
                || booking.getStatus() == BookingStatus.CHECKED_IN;
    }

    // Checks whether an active booking occupies the room on a date
    // (cancelled and completed bookings no longer hold the room)
    public boolean isBookedOn(Room room, LocalDate date) {
        for (Booking booking : bookings) {
            if (isActive(booking)
                    && booking.getRoom().equals(room)
                    && !date.isBefore(booking.getCheckInDate())
                    && date.isBefore(booking.getCheckOutDate())) {
                return true;
            }
        }
        return false;
    }

    // Retrieve all rooms (read-only: changes must go through this class)
    public List<Room> getRooms() {
        return Collections.unmodifiableList(rooms);
    }

    // Retrieve all guests
    public List<Guest> getGuests() {
        return Collections.unmodifiableList(guests);
    }

    // Retrieve all bookings
    public List<Booking> getBookings() {
        return Collections.unmodifiableList(bookings);
    }
}
