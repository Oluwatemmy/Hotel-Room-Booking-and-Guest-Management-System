package hotelmanagement.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Booking {

    private final String bookingId;
    private final Room room;
    private final Guest guest;
    private final LocalDate checkInDate;
    private final LocalDate checkOutDate;

    // Rate agreed when the booking was made
    private final double nightlyRate;

    private BookingStatus status;

    // Set when the guest checks out; null until then
    private LocalDate actualCheckOutDate;

    // Constructor
    public Booking(
            String bookingId,
            Room room,
            Guest guest,
            LocalDate checkInDate,
            LocalDate checkOutDate
    ) {

        if (bookingId == null || bookingId.isBlank()) {
            throw new IllegalArgumentException("Booking ID cannot be empty.");
        }

        if (room == null || guest == null) {
            throw new IllegalArgumentException(
                    "A booking needs a room and a guest."
            );
        }

        if (checkInDate == null || checkOutDate == null) {
            throw new IllegalArgumentException("Booking dates cannot be empty.");
        }

        if (!checkOutDate.isAfter(checkInDate)) {
            throw new IllegalArgumentException(
                    "Check-out date must be after check-in date."
            );
        }

        this.bookingId = bookingId;
        this.room = room;
        this.guest = guest;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.nightlyRate = room.getNightlyRate();
        this.status = BookingStatus.CONFIRMED;
    }

    // Getters
    public String getBookingId() {
        return bookingId;
    }

    public Room getRoom() {
        return room;
    }

    public Guest getGuest() {
        return guest;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }

    public BookingStatus getStatus() {
        return status;
    }

    // Confirmed and checked-in bookings still hold their room
    public boolean isActive() {
        return status == BookingStatus.CONFIRMED
                || status == BookingStatus.CHECKED_IN;
    }

    // State changes. The status can only move along these paths:
    // CONFIRMED -> CHECKED_IN -> COMPLETED, or CONFIRMED -> CANCELLED

    public void checkIn() {

        if (status != BookingStatus.CONFIRMED) {
            throw new IllegalArgumentException(
                    "Only a confirmed booking can be checked in."
            );
        }

        status = BookingStatus.CHECKED_IN;
    }

    public void checkOut(LocalDate date) {

        if (status != BookingStatus.CHECKED_IN) {
            throw new IllegalArgumentException(
                    "Only a checked-in booking can be checked out."
            );
        }

        if (date == null) {
            throw new IllegalArgumentException(
                    "Check-out date cannot be empty."
            );
        }

        actualCheckOutDate = date;
        status = BookingStatus.COMPLETED;
    }

    public void cancel() {

        if (status == BookingStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    "This booking has already been cancelled."
            );
        }

        if (status != BookingStatus.CONFIRMED) {
            throw new IllegalArgumentException(
                    "This booking can no longer be cancelled."
            );
        }

        status = BookingStatus.CANCELLED;
    }

    // Nights charged. A guest who leaves early pays only for the nights
    // stayed (at least one); otherwise the booked nights are charged
    public long getNumberOfNights() {

        LocalDate end = checkOutDate;

        if (actualCheckOutDate != null
                && actualCheckOutDate.isBefore(checkOutDate)) {

            end = actualCheckOutDate.isAfter(checkInDate)
                    ? actualCheckOutDate
                    : checkInDate.plusDays(1);
        }

        return ChronoUnit.DAYS.between(checkInDate, end);
    }

    public double getTotalCost() {
        return getNumberOfNights() * nightlyRate;
    }
}
