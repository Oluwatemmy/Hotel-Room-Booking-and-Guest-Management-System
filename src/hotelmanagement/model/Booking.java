package hotelmanagement.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Booking {

    private String bookingId;
    private Room room;
    private Guest guest;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private double totalCost;
    private BookingStatus status;

    // Constructor
    public Booking(
            String bookingId,
            Room room,
            Guest guest,
            LocalDate checkInDate,
            LocalDate checkOutDate,
            double totalCost
    ) {

        if (checkInDate == null || checkOutDate == null) {
            throw new IllegalArgumentException("Booking dates cannot be empty.");
        }

        if (!checkOutDate.isAfter(checkInDate)) {
            throw new IllegalArgumentException(
                    "Check-out date must be after check-in date."
            );
        }

        if (totalCost <= 0) {
            throw new IllegalArgumentException(
                    "Total cost must be greater than zero."
            );
        }

        this.bookingId = bookingId;
        this.room = room;
        this.guest = guest;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.totalCost = totalCost;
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

    public double getTotalCost() {
        return totalCost;
    }

    public BookingStatus getStatus() {
        return status;
    }

    // Update booking status
    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    // Calculate number of nights
    public long getNumberOfNights() {
        return ChronoUnit.DAYS.between(checkInDate, checkOutDate);
    }
}

