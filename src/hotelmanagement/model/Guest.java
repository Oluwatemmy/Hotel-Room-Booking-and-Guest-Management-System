
package hotelmanagement.model;

public class Guest {

    private String guestId;
    private String name;
    private String email;
    private String phone;

    // Constructor
    public Guest(String guestId, String name, String email, String phone) {

        // Letters, spaces, apostrophes, hyphens and full stops only. This
        // also stops text such as "<html>...", which Swing would render
        // as HTML in tables and dropdowns
        if (name == null || !name.matches("\\p{L}[\\p{L} .'-]*")) {
            throw new IllegalArgumentException(
                    "Name must start with a letter and may only contain " +
                            "letters, spaces, apostrophes, hyphens and full stops."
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

