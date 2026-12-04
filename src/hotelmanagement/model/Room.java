
package hotelmanagement.model;

public class Room {

    // Room attributes
    private String roomNumber;
    private String roomType;
    private double nightlyRate;
    private RoomStatus status;

    // Constructor
    public Room(String roomNumber, String roomType, double nightlyRate) {

        if (roomNumber == null || roomNumber.isBlank()) {
            throw new IllegalArgumentException("Room number cannot be empty.");
        }

        if (roomType == null || roomType.isBlank()) {
            throw new IllegalArgumentException("Room type cannot be empty.");
        }

        // Also rejects NaN and Infinity, which "<= 0" would let through
        if (!(nightlyRate > 0) || Double.isInfinite(nightlyRate)) {
            throw new IllegalArgumentException("Nightly rate must be greater than zero.");
        }

        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.nightlyRate = nightlyRate;
        this.status = RoomStatus.AVAILABLE;
    }

    // Getters
    public String getRoomNumber() {
        return roomNumber;
    }

    public String getRoomType() {
        return roomType;
    }

    public double getNightlyRate() {
        return nightlyRate;
    }

    public RoomStatus getStatus() {
        return status;
    }

    // Setter
    public void setStatus(RoomStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Room status cannot be null.");
        }

        // Guard invalid state transitions
        if (this.status == RoomStatus.BOOKED
                && status == RoomStatus.MAINTENANCE) {
            throw new IllegalArgumentException(
                    "An occupied room cannot be put under maintenance. " +
                            "Check the guest out first."
            );
        }

        if (this.status == RoomStatus.MAINTENANCE
                && status == RoomStatus.BOOKED) {
            throw new IllegalArgumentException(
                    "A room under maintenance cannot be occupied."
            );
        }

        this.status = status;
    }

    // Display room details
    @Override
    public String toString() {
        return "Room Number: " + roomNumber +
                "\nRoom Type: " + roomType +
                "\nNightly Rate: " + nightlyRate +
                "\nRoom Status: " + status;
    }
}

