
package hotelmanagement.model;

public class Room {

    private static final double MAX_NIGHTLY_RATE = 1_000_000_000;

    // Room attributes
    private final String roomNumber;
    private final RoomType roomType;
    private final double nightlyRate;
    private RoomStatus status;

    // Constructor
    public Room(String roomNumber, RoomType roomType, double nightlyRate) {

        if (roomNumber == null || roomNumber.isBlank()) {
            throw new IllegalArgumentException("Room number cannot be empty.");
        }

        if (roomType == null) {
            throw new IllegalArgumentException("Room type cannot be empty.");
        }

        // Letters, digits and hyphens only. This also stops text such as
        // "<html>...", which Swing would render as HTML in tables
        if (!roomNumber.matches("[A-Za-z0-9-]+")) {
            throw new IllegalArgumentException(
                    "Room number may only contain letters, digits and hyphens."
            );
        }

        // Written this way so NaN and Infinity are rejected too
        if (!(nightlyRate > 0) || nightlyRate > MAX_NIGHTLY_RATE) {
            throw new IllegalArgumentException(
                    "Nightly rate must be greater than zero " +
                            "and at most 1,000,000,000."
            );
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

    public RoomType getRoomType() {
        return roomType;
    }

    public double getNightlyRate() {
        return nightlyRate;
    }

    public RoomStatus getStatus() {
        return status;
    }

    // Setter. Only the forbidden transitions are blocked here; rules that
    // depend on bookings are enforced by Hotel.setRoomStatus()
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

