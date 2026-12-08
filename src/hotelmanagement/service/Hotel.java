
package hotelmanagement.service;

import hotelmanagement.model.Room;
import hotelmanagement.model.RoomStatus;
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

    // Add a room; room numbers must be unique
    public void addRoom(Room room) {

        if (room == null) {
            throw new IllegalArgumentException("Room cannot be empty.");
        }

        for (Room existing : rooms) {
            if (existing.getRoomNumber()
                    .equalsIgnoreCase(room.getRoomNumber())) {
                throw new IllegalArgumentException(
                        "This room number already exists."
                );
            }
        }

        rooms.add(room);
    }

    // Add a guest; guest IDs must be unique
    public void addGuest(Guest guest) {

        if (guest == null) {
            throw new IllegalArgumentException("Guest cannot be empty.");
        }

        for (Guest existing : guests) {
            if (existing.getGuestId().equals(guest.getGuestId())) {
                throw new IllegalArgumentException(
                        "This guest ID already exists."
                );
            }
        }

        guests.add(guest);
        guestCounter++;
    }

    // Add a booking
    public void addBooking(Booking booking) {

        if (booking == null) {
            throw new IllegalArgumentException("Booking cannot be empty.");
        }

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

        cancelNoShows(LocalDate.now());

        Booking active = findActiveBooking(room);

        if (active != null) {
            throw new IllegalArgumentException(
                    "This room has an active booking (" +
                            active.getBookingId() +
                            "). Cancel or check it out first."
            );
        }

        rooms.remove(room);
    }

    // Remove a guest, unless they still have an active booking
    public void removeGuest(Guest guest) {

        cancelNoShows(LocalDate.now());

        for (Booking booking : bookings) {
            if (booking.isActive() && booking.getGuest().equals(guest)) {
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
        if (booking != null && booking.isActive()) {
            throw new IllegalArgumentException(
                    "Cancel or check out this booking before deleting it."
            );
        }
        bookings.remove(booking);
    }

    // Manually change a room's status (maintenance on / off). Unlike
    // Room.setStatus(), this also checks the room's bookings
    public void setRoomStatus(Room room, RoomStatus newStatus) {

        if (room == null || !rooms.contains(room)) {
            throw new IllegalArgumentException(
                    "This room is not registered in the hotel."
            );
        }

        if (newStatus == RoomStatus.BOOKED) {
            throw new IllegalArgumentException(
                    "A room only becomes BOOKED when a guest checks in."
            );
        }

        // An occupied room is only released by checking out
        if (room.getStatus() == RoomStatus.BOOKED) {
            throw new IllegalArgumentException(
                    "Room " + room.getRoomNumber() + " is occupied. " +
                            "Check the guest out first."
            );
        }

        cancelNoShows(LocalDate.now());

        Booking active = findActiveBooking(room);

        if (room.getStatus() == newStatus) {

            // Shown as BOOKED because of a reservation covering today
            if (active != null && isBookedOn(room, LocalDate.now())) {
                throw new IllegalArgumentException(
                        "Room " + room.getRoomNumber() +
                                " is reserved for today. Cancel the booking " +
                                "to free it."
                );
            }

            throw new IllegalArgumentException(
                    "This room already has that status."
            );
        }

        // A reserved room cannot be taken out of service: the guest
        // would have nowhere to check in
        if (newStatus == RoomStatus.MAINTENANCE && active != null) {
            throw new IllegalArgumentException(
                    "Room " + room.getRoomNumber() +
                            " has an active booking (" +
                            active.getBookingId() +
                            "). Cancel it before maintenance."
            );
        }

        room.setStatus(newStatus);
    }

    // The single answer to "what state is this room in on this date?":
    // MAINTENANCE if out of service, BOOKED if occupied or reserved for
    // the date, otherwise AVAILABLE
    public RoomStatus getStatusOn(Room room, LocalDate date) {

        if (room.getStatus() == RoomStatus.MAINTENANCE) {
            return RoomStatus.MAINTENANCE;
        }

        if (room.getStatus() == RoomStatus.BOOKED
                || isBookedOn(room, date)) {
            return RoomStatus.BOOKED;
        }

        return RoomStatus.AVAILABLE;
    }

    // Cancels confirmed bookings whose whole stay has passed without a
    // check-in, so they stop holding their room and guest. Returns how
    // many were cancelled
    public int cancelNoShows(LocalDate today) {

        int cancelled = 0;

        for (Booking booking : bookings) {
            if (booking.getStatus() == BookingStatus.CONFIRMED
                    && !today.isBefore(booking.getCheckOutDate())) {
                booking.cancel();
                cancelled++;
            }
        }

        return cancelled;
    }

    // First confirmed or checked-in booking for the room, or null
    private Booking findActiveBooking(Room room) {
        for (Booking booking : bookings) {
            if (booking.isActive() && booking.getRoom().equals(room)) {
                return booking;
            }
        }
        return null;
    }

    // Checks whether an active booking occupies the room on a date
    // (cancelled and completed bookings no longer hold the room)
    public boolean isBookedOn(Room room, LocalDate date) {
        for (Booking booking : bookings) {
            if (booking.isActive()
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
