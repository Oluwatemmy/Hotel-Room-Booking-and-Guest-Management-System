package hotelmanagement.gui;

import hotelmanagement.model.Guest;
import hotelmanagement.model.Room;
import hotelmanagement.service.Hotel;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private JPanel contentPanel;

    // One shared hotel object for the entire application
    private final Hotel hotel = createDemoHotel();

    // Create each panel only once
    private final DashboardPanel dashboardPanel = new DashboardPanel(hotel);
    private final RoomPanel roomPanel = new RoomPanel(hotel);
    private final GuestPanel guestPanel = new GuestPanel(hotel);
    private final BookingPanel bookingPanel = new BookingPanel(hotel);

    public MainFrame() {

        setTitle("Hotel Management System");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(new Color(35, 45, 60));
        sidebar.setLayout(new GridLayout(6, 1, 0, 10));

        JLabel title = new JLabel(
                "HOTEL SYSTEM",
                SwingConstants.CENTER
        );

        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 20));

        JButton dashboardButton = new JButton("Dashboard");
        JButton roomsButton = new JButton("Rooms");
        JButton guestsButton = new JButton("Guests");
        JButton bookingsButton = new JButton("Bookings");
        JButton exitButton = new JButton("Exit");

        styleButton(dashboardButton);
        styleButton(roomsButton);
        styleButton(guestsButton);
        styleButton(bookingsButton);
        styleButton(exitButton);

        sidebar.add(title);
        sidebar.add(dashboardButton);
        sidebar.add(roomsButton);
        sidebar.add(guestsButton);
        sidebar.add(bookingsButton);
        sidebar.add(exitButton);

        // Main content area
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.add(dashboardPanel, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        // Navigation
        dashboardButton.addActionListener(e -> {
            dashboardPanel.refreshData();
            showPanel(dashboardPanel);
        });

        roomsButton.addActionListener(e -> {
            roomPanel.refreshRoomTable();
            showPanel(roomPanel);
        });

        guestsButton.addActionListener(e ->
                showPanel(guestPanel));

        bookingsButton.addActionListener(e -> {
            bookingPanel.refreshData();
            showPanel(bookingPanel);
        });

        exitButton.addActionListener(e ->
                System.exit(0));
    }

    // Sample data so the app does not start empty
    private static Hotel createDemoHotel() {

        Hotel hotel = new Hotel();

        hotel.addRoom(new Room("101", "Single", 15000));
        hotel.addRoom(new Room("102", "Double", 25000));
        hotel.addRoom(new Room("201", "Deluxe", 40000));
        hotel.addRoom(new Room("301", "Suite", 75000));

        hotel.addGuest(new Guest(
                hotel.nextGuestId(),
                "Ada Okafor", "ada@example.com", "08012345678"
        ));
        hotel.addGuest(new Guest(
                hotel.nextGuestId(),
                "Tunde Bello", "tunde@example.com", "08087654321"
        ));

        return hotel;
    }

    private void showPanel(JPanel panel) {

        contentPanel.removeAll();
        contentPanel.add(panel, BorderLayout.CENTER);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void styleButton(JButton button) {

        button.setFont(new Font("Arial", Font.BOLD, 15));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(55, 70, 90));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
