package hotelmanagement.service;

import hotelmanagement.model.Booking;
import hotelmanagement.model.BookingStatus;
import hotelmanagement.model.Guest;
import hotelmanagement.model.Room;
import hotelmanagement.model.RoomStatus;
import hotelmanagement.util.DateValidator;

import java.time.LocalDate;

public class BookingManager {

    private final Hotel hotel;

    public BookingManager(Hotel hotel) {
        this.hotel = hotel;
    }

    // Create a new booking
    public Booking createBooking(
            Room room,
            Guest guest,
            LocalDate checkIn,
            LocalDate checkOut
    ) {

        // Validate selected room and guest
        if (room == null || guest == null) {
            throw new IllegalArgumentException(
                    "Please select a valid room and guest."
            );
        }

        if (!hotel.getRooms().contains(room)) {
            throw new IllegalArgumentException(
                    "This room is not registered in the hotel."
            );
        }

        if (!hotel.getGuests().contains(guest)) {
            throw new IllegalArgumentException(
                    "This guest is not registered in the hotel."
            );
        }

        // Validate booking dates
        if (!DateValidator.areDatesValid(checkIn, checkOut)) {
            throw new IllegalArgumentException(
                    "Invalid dates. Check-in must not be in the past, " +
                            "and check-out must be after check-in."
            );
        }

        // Check whether the room is under maintenance
        if (room.getStatus() == RoomStatus.MAINTENANCE) {
            throw new IllegalArgumentException(
                    "This room is currently under maintenance."
            );
        }

        // Check for overlapping bookings
        for (Booking existingBooking : hotel.getBookings()) {

            if (existingBooking.getRoom().equals(room)
                    && existingBooking.getStatus() != BookingStatus.CANCELLED
                    && existingBooking.getStatus() != BookingStatus.COMPLETED) {

                boolean overlaps = DateValidator.doDatesOverlap(
                        checkIn,
                        checkOut,
                        existingBooking.getCheckInDate(),
                        existingBooking.getCheckOutDate()
                );

                if (overlaps) {
                    throw new IllegalArgumentException(
                            "This room is already booked for the selected dates."
                    );
                }
            }
        }

        // Calculate booking cost
        long nights = java.time.temporal.ChronoUnit.DAYS.between(
                checkIn,
                checkOut
        );

        double totalCost = nights * room.getNightlyRate();

        // Generate booking ID
        String bookingId = hotel.nextBookingId();

        // Create and store booking
        Booking booking = new Booking(
                bookingId,
                room,
                guest,
                checkIn,
                checkOut,
                totalCost
        );

        hotel.addBooking(booking);

        return booking;
    }

    // Cancel an existing booking
    public void cancelBooking(Booking booking) {

        if (booking == null || !hotel.getBookings().contains(booking)) {
            throw new IllegalArgumentException(
                    "Booking not found."
            );
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    "This booking has already been cancelled."
            );
        }

        if (booking.getStatus() == BookingStatus.CHECKED_IN
                || booking.getStatus() == BookingStatus.COMPLETED) {
            throw new IllegalArgumentException(
                    "This booking can no longer be cancelled."
            );
        }

        booking.setStatus(BookingStatus.CANCELLED);
    }

    // Check a guest in: booking CONFIRMED -> CHECKED_IN, room -> BOOKED
    public void checkIn(Booking booking) {

        if (booking == null || !hotel.getBookings().contains(booking)) {
            throw new IllegalArgumentException("Booking not found.");
        }

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalArgumentException(
                    "Only a confirmed booking can be checked in."
            );
        }

        LocalDate today = LocalDate.now();

        if (today.isBefore(booking.getCheckInDate())
                || !today.isBefore(booking.getCheckOutDate())) {
            throw new IllegalArgumentException(
                    "Check-in is only possible between the check-in date " +
                            "and the day before check-out."
            );
        }

        Room room = booking.getRoom();

        if (room.getStatus() == RoomStatus.BOOKED) {
            throw new IllegalArgumentException(
                    "This room is still occupied by another guest."
            );
        }

        // Throws if the room is under maintenance
        room.setStatus(RoomStatus.BOOKED);
        booking.setStatus(BookingStatus.CHECKED_IN);
    }

    // Check a guest out: booking CHECKED_IN -> COMPLETED, room -> AVAILABLE
    public void checkOut(Booking booking) {

        if (booking == null || !hotel.getBookings().contains(booking)) {
            throw new IllegalArgumentException("Booking not found.");
        }

        if (booking.getStatus() != BookingStatus.CHECKED_IN) {
            throw new IllegalArgumentException(
                    "Only a checked-in booking can be checked out."
            );
        }

        booking.getRoom().setStatus(RoomStatus.AVAILABLE);
        booking.setStatus(BookingStatus.COMPLETED);
    }

    // Retrieve all bookings
    public java.util.List<Booking> getAllBookings() {
        return hotel.getBookings();
    }
}
