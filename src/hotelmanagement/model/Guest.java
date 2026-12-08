
package hotelmanagement.model;

public class Guest {

    private final String guestId;
    private final String name;
    private final String email;
    private final String phone;

    // Constructor
    public Guest(String guestId, String name, String email, String phone) {

        if (guestId == null || guestId.isBlank()) {
            throw new IllegalArgumentException("Guest ID cannot be empty.");
        }

        // Letters, spaces, apostrophes, hyphens and full stops only. This
        // also stops text such as "<html>...", which Swing would render
        // as HTML in tables and dropdowns
        if (name == null || !name.matches("\\p{L}[\\p{L} .'-]*")) {
            throw new IllegalArgumentException(
                    "Name must start with a letter and may only contain " +
                            "letters, spaces, apostrophes, hyphens and full stops."
            );
        }

        if (email == null
                || !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException(
                    "Please enter a valid email address."
            );
        }

        // Optional leading +, then 7 to 15 digits
        if (phone == null || !phone.matches("\\+?[0-9]{7,15}")) {
            throw new IllegalArgumentException(
                    "Please enter a valid phone number."
            );
        }

        this.guestId = guestId;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    // Getters
    public String getGuestId() {
        return guestId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }
}
