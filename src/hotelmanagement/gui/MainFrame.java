package hotelmanagement.gui;

import hotelmanagement.model.Guest;
import hotelmanagement.model.Room;
import hotelmanagement.model.RoomType;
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

    private final JButton[] navButtons = new JButton[4];

    // Shared fonts must be set before the panels above are created
    static {
        Theme.apply();
    }

    public MainFrame() {

        setTitle("Hotel Management System");
        setSize(1100, 720);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        // Sidebar
        JLabel title = new JLabel("Hotel System");
        title.setForeground(Color.WHITE);
        title.setFont(Theme.font(Font.BOLD, 18));
        title.setBorder(BorderFactory.createEmptyBorder(8, 14, 18, 14));

        JButton dashboardButton = new JButton("Dashboard");
        JButton roomsButton = new JButton("Rooms");
        JButton guestsButton = new JButton("Guests");
        JButton bookingsButton = new JButton("Bookings");
        JButton exitButton = new JButton("Exit");

        navButtons[0] = dashboardButton;
        navButtons[1] = roomsButton;
        navButtons[2] = guestsButton;
        navButtons[3] = bookingsButton;

        JPanel navigation = new JPanel(new GridLayout(0, 1, 0, 4));
        navigation.setOpaque(false);
        navigation.add(title);

        for (JButton button : navButtons) {
            styleButton(button);
            navigation.add(button);
        }

        styleButton(exitButton);

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBackground(Theme.SIDEBAR);
        sidebar.setBorder(BorderFactory.createEmptyBorder(16, 10, 16, 10));
        sidebar.add(navigation, BorderLayout.NORTH);
        sidebar.add(exitButton, BorderLayout.SOUTH);

        // Main content area
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.add(dashboardPanel, BorderLayout.CENTER);
        setActive(dashboardButton);

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        // Navigation
        dashboardButton.addActionListener(e -> {
            dashboardPanel.refreshData();
            showPanel(dashboardPanel, dashboardButton);
        });

        roomsButton.addActionListener(e -> {
            roomPanel.refreshRoomTable();
            showPanel(roomPanel, roomsButton);
        });

        guestsButton.addActionListener(e ->
                showPanel(guestPanel, guestsButton));

        bookingsButton.addActionListener(e -> {
            bookingPanel.refreshData();
            showPanel(bookingPanel, bookingsButton);
        });

        exitButton.addActionListener(e ->
                System.exit(0));
    }

    // Sample data so the app does not start empty
    private static Hotel createDemoHotel() {

        Hotel hotel = new Hotel();

        hotel.addRoom(new Room("101", RoomType.SINGLE, 15000));
        hotel.addRoom(new Room("102", RoomType.DOUBLE, 25000));
        hotel.addRoom(new Room("201", RoomType.DELUXE, 40000));
        hotel.addRoom(new Room("301", RoomType.SUITE, 75000));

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

    private void showPanel(JPanel panel, JButton source) {

        contentPanel.removeAll();
        contentPanel.add(panel, BorderLayout.CENTER);

        contentPanel.revalidate();
        contentPanel.repaint();

        setActive(source);
    }

    // Highlights the sidebar button of the screen being shown
    private void setActive(JButton active) {

        for (JButton button : navButtons) {
            boolean selected = button == active;
            button.setBackground(
                    selected ? Theme.SIDEBAR_ACTIVE : Theme.SIDEBAR
            );
            button.setForeground(
                    selected ? Color.WHITE : Theme.SIDEBAR_TEXT
            );
        }
    }

    private void styleButton(JButton button) {

        button.setFont(Theme.font(Font.PLAIN, 14));
        button.setForeground(Theme.SIDEBAR_TEXT);
        button.setBackground(Theme.SIDEBAR);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
