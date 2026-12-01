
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

        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 247, 250));

        // Dashboard heading
        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 10, 25)
        );

        JLabel subtitle = new JLabel(
                "Overview of your hotel operations"
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 15));
        subtitle.setForeground(Color.GRAY);

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.setBorder(
                BorderFactory.createEmptyBorder(0, 25, 15, 25)
        );

        heading.add(title, BorderLayout.NORTH);
        heading.add(subtitle, BorderLayout.CENTER);

        // Statistics panel
        JPanel statisticsPanel = new JPanel(
                new GridLayout(2, 3, 20, 20)
        );
        statisticsPanel.setOpaque(false);
        statisticsPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 25, 20, 25)
        );

        totalRoomsValue = new JLabel("0");
        availableRoomsValue = new JLabel("0");
        totalGuestsValue = new JLabel("0");
        totalBookingsValue = new JLabel("0");
        confirmedBookingsValue = new JLabel("0");
        cancelledBookingsValue = new JLabel("0");

        statisticsPanel.add(createCard(
                "Total Rooms",
                totalRoomsValue,
                new Color(52, 152, 219)
        ));

        statisticsPanel.add(createCard(
                "Available Today",
                availableRoomsValue,
                new Color(46, 204, 113)
        ));

        statisticsPanel.add(createCard(
                "Registered Guests",
                totalGuestsValue,
                new Color(155, 89, 182)
        ));

        statisticsPanel.add(createCard(
                "Total Bookings",
                totalBookingsValue,
                new Color(230, 126, 34)
        ));

        statisticsPanel.add(createCard(
                "Confirmed Bookings",
                confirmedBookingsValue,
                new Color(22, 160, 133)
        ));

        statisticsPanel.add(createCard(
                "Cancelled Bookings",
                cancelledBookingsValue,
                new Color(231, 76, 60)
        ));

        // Revenue section
        JPanel revenuePanel = new JPanel(new BorderLayout());
        revenuePanel.setBackground(Color.WHITE);
        revenuePanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(220, 225, 230)
                        ),
                        BorderFactory.createEmptyBorder(20, 25, 20, 25)
                )
        );

        JLabel revenueTitle = new JLabel("Total Booking Value");
        revenueTitle.setFont(new Font("Arial", Font.BOLD, 17));

        revenueValue = new JLabel("₦0.00");
        revenueValue.setFont(new Font("Arial", Font.BOLD, 28));
        revenueValue.setForeground(new Color(39, 174, 96));

        revenuePanel.add(revenueTitle, BorderLayout.NORTH);
        revenuePanel.add(revenueValue, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(
                BorderFactory.createEmptyBorder(0, 25, 25, 25)
        );

        bottomPanel.add(revenuePanel, BorderLayout.CENTER);

        // Main layout
        JPanel content = new JPanel(new BorderLayout(15, 15));
        content.setOpaque(false);

        content.add(heading, BorderLayout.NORTH);
        content.add(statisticsPanel, BorderLayout.CENTER);
        content.add(bottomPanel, BorderLayout.SOUTH);

        add(content, BorderLayout.CENTER);

        refreshData();
    }

    // Creates an individual statistics card
    private JPanel createCard(
            String heading,
            JLabel value,
            Color accentColor
    ) {

        JPanel card = new JPanel(new BorderLayout(10, 15));
        card.setBackground(Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                0, 5, 0, 0, accentColor
                        ),
                        BorderFactory.createEmptyBorder(20, 20, 20, 20)
                )
        );

        JLabel headingLabel = new JLabel(heading);
        headingLabel.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        value.setFont(
                new Font("Arial", Font.BOLD, 30)
        );

        card.add(headingLabel, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);

        return card;
    }

    // Updates dashboard statistics
    public void refreshData() {

        LocalDate today = LocalDate.now();

        int totalRooms = hotel.getRooms().size();
        int availableRooms = 0;

        // Calculate rooms available today
        for (Room room : hotel.getRooms()) {

            // Rooms under maintenance or marked as booked are excluded
            if (room.getStatus() != RoomStatus.AVAILABLE) {
                continue;
            }

            boolean isBookedToday = false;

            for (Booking booking : hotel.getBookings()) {

                // Cancelled bookings do not occupy rooms
                if (booking.getStatus() == BookingStatus.CANCELLED) {
                    continue;
                }

                // Check whether the booking covers today's date
                if (booking.getRoom().equals(room)
                        && !today.isBefore(booking.getCheckInDate())
                        && today.isBefore(booking.getCheckOutDate())) {

                    isBookedToday = true;
                    break;
                }
            }

            if (!isBookedToday) {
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
