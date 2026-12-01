
package hotelmanagement.service;

import hotelmanagement.model.Room;
import hotelmanagement.model.Guest;
import hotelmanagement.model.Booking;

import java.util.ArrayList;
import java.util.List;

public class Hotel {

    private final List<Room> rooms = new ArrayList<>();
    private final List<Guest> guests = new ArrayList<>();
    private final List<Booking> bookings = new ArrayList<>();

    // Add a room
    public void addRoom(Room room) {
        rooms.add(room);
    }

    // Add a guest
    public void addGuest(Guest guest) {
        guests.add(guest);
    }

    // Add a booking
    public void addBooking(Booking booking) {
        bookings.add(booking);
    }

    // Retrieve all rooms
    public List<Room> getRooms() {
        return rooms;
    }

    // Retrieve all guests
    public List<Guest> getGuests() {
        return guests;
    }

    // Retrieve all bookings
    public List<Booking> getBookings() {
        return bookings;
    }
}
