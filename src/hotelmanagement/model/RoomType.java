package hotelmanagement.model;

public enum RoomType {
    SINGLE("Single"),
    DOUBLE("Double"),
    DELUXE("Deluxe"),
    SUITE("Suite");

    private final String label;

    RoomType(String label) {
        this.label = label;
    }

    // Shown in tables and dropdowns
    @Override
    public String toString() {
        return label;
    }
}
