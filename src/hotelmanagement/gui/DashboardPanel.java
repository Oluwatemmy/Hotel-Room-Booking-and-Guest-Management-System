
package hotelmanagement.gui;

import hotelmanagement.model.Booking;
import hotelmanagement.model.BookingStatus;
import hotelmanagement.model.Room;
import hotelmanagement.model.RoomStatus;
import hotelmanagement.service.Hotel;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class DashboardPanel extends JPanel {

    private final Hotel hotel;

    private JLabel totalRoomsValue;
    private JLabel availableRoomsValue;
    private JLabel totalGuestsValue;
    private JLabel totalBookingsValue;
    private JLabel confirmedBookingsValue;
    private JLabel cancelledBookingsValue;
    private JLabel revenueValue;

    public DashboardPanel(Hotel hotel) {

        this.hotel = hotel;

        setLayout(new BorderLayout(0, 15));
        setBackground(Theme.BACKGROUND);
        setBorder(Theme.pagePadding());

        // Dashboard heading
        JLabel title = new JLabel("Dashboard");
        Theme.title(title);
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 2, 0));

        JLabel subtitle = new JLabel(
                "Overview of your hotel operations"
        );
        subtitle.setForeground(Theme.MUTED);

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);

        heading.add(title, BorderLayout.NORTH);
        heading.add(subtitle, BorderLayout.CENTER);

        // Statistics panel
        JPanel statisticsPanel = new JPanel(
                new GridLayout(2, 3, 15, 15)
        );
        statisticsPanel.setOpaque(false);

        totalRoomsValue = new JLabel("0");
        availableRoomsValue = new JLabel("0");
        totalGuestsValue = new JLabel("0");
        totalBookingsValue = new JLabel("0");
        confirmedBookingsValue = new JLabel("0");
        cancelledBookingsValue = new JLabel("0");
        revenueValue = new JLabel("₦0.00");

        statisticsPanel.add(createCard("Total Rooms", totalRoomsValue));
        statisticsPanel.add(
                createCard("Available Today", availableRoomsValue)
        );
        statisticsPanel.add(
                createCard("Registered Guests", totalGuestsValue)
        );
        statisticsPanel.add(
                createCard("Total Bookings", totalBookingsValue)
        );
        statisticsPanel.add(
                createCard("Confirmed Bookings", confirmedBookingsValue)
        );
        statisticsPanel.add(
                createCard("Cancelled Bookings", cancelledBookingsValue)
        );

        // Revenue section: the one figure shown in the accent colour
        JPanel revenuePanel = createCard("Total Booking Value", revenueValue);
        revenueValue.setForeground(Theme.ACCENT);

        add(heading, BorderLayout.NORTH);
        add(statisticsPanel, BorderLayout.CENTER);
        add(revenuePanel, BorderLayout.SOUTH);

        refreshData();
    }

    // Creates an individual statistics card
    private JPanel createCard(String heading, JLabel value) {

        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Theme.SURFACE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Theme.BORDER),
                        BorderFactory.createEmptyBorder(18, 20, 18, 20)
                )
        );

        JLabel headingLabel = new JLabel(heading);
        headingLabel.setForeground(Theme.MUTED);

        value.setFont(Theme.font(Font.BOLD, 28));
        value.setForeground(Theme.TEXT);

        card.add(headingLabel, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);

        return card;
    }

    // Updates dashboard statistics
    public void refreshData() {

        LocalDate today = LocalDate.now();

        int totalRooms = hotel.getRooms().size();
        int availableRooms = 0;

        // Bookings whose stay has passed without a check-in are cancelled
        hotel.cancelNoShows(today);

        // Rooms under maintenance, occupied or reserved today are excluded
        for (Room room : hotel.getRooms()) {

            if (hotel.getStatusOn(room, today) == RoomStatus.AVAILABLE) {
                availableRooms++;
            }
        }

        int totalBookings = hotel.getBookings().size();
        int confirmedBookings = 0;
        int cancelledBookings = 0;

        double totalRevenue = 0;

        // Calculate booking statistics
        for (Booking booking : hotel.getBookings()) {

            if (booking.getStatus() == BookingStatus.CONFIRMED) {
                confirmedBookings++;
            }

            if (booking.getStatus() == BookingStatus.CANCELLED) {
                cancelledBookings++;
            } else {
                totalRevenue += booking.getTotalCost();
            }
        }

        // Update dashboard values
        totalRoomsValue.setText(String.valueOf(totalRooms));

        availableRoomsValue.setText(
                String.valueOf(availableRooms)
        );

        totalGuestsValue.setText(
                String.valueOf(hotel.getGuests().size())
        );

        totalBookingsValue.setText(
                String.valueOf(totalBookings)
        );

        confirmedBookingsValue.setText(
                String.valueOf(confirmedBookings)
        );

        cancelledBookingsValue.setText(
                String.valueOf(cancelledBookings)
        );

        revenueValue.setText(
                String.format("₦%,.2f", totalRevenue)
        );
    }
}
