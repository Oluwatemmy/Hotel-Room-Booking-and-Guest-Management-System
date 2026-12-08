
package hotelmanagement.gui;

import hotelmanagement.model.Booking;
import hotelmanagement.model.Guest;
import hotelmanagement.model.Room;
import hotelmanagement.service.BookingManager;
import hotelmanagement.service.Hotel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.function.Consumer;

public class BookingPanel extends JPanel {

    private final Hotel hotel;
    private final BookingManager bookingManager;

    private JComboBox<Room> roomBox;
    private JComboBox<Guest> guestBox;

    private JTextField checkInField;
    private JTextField checkOutField;

    private DefaultTableModel tableModel;

    public BookingPanel(Hotel hotel) {

        this.hotel = hotel;
        this.bookingManager = new BookingManager(hotel);

        setLayout(new BorderLayout(0, 15));
        setBackground(Theme.BACKGROUND);
        setBorder(Theme.pagePadding());

        // Page title
        JLabel title = new JLabel("Booking Management");
        Theme.title(title);

        // Booking form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Theme.SURFACE);
        formPanel.setBorder(
                Theme.card("Create New Booking")
        );

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        roomBox = new JComboBox<>();
        guestBox = new JComboBox<>();

        checkInField = new JTextField(12);
        checkOutField = new JTextField(12);

        addFormField(formPanel, gbc, 0, "Select Room:", roomBox);
        addFormField(formPanel, gbc, 1, "Select Guest:", guestBox);
        addFormField(formPanel, gbc, 2, "Check-in (YYYY-MM-DD):", checkInField);
        addFormField(formPanel, gbc, 3, "Check-out (YYYY-MM-DD):", checkOutField);

        // Display room information in the dropdown
        roomBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus
            ) {
                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus
                );

                if (value instanceof Room) {
                    Room room = (Room) value;
                    setText(
                            room.getRoomNumber() + " - " +
                                    room.getRoomType() + " (₦" +
                                    String.format("%,.2f", room.getNightlyRate()) + ")"
                    );
                }

                return this;
            }
        });

        // Display guest information in the dropdown
        guestBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus
            ) {
                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus
                );

                if (value instanceof Guest) {
                    Guest guest = (Guest) value;
                    setText(
                            guest.getName() + " (" +
                                    guest.getGuestId() + ")"
                    );
                }

                return this;
            }
        });

        JButton bookButton = new JButton("Create Booking");
        JButton clearButton = new JButton("Clear");

        gbc.gridx = 0;
        gbc.gridy = 4;
        formPanel.add(bookButton, gbc);

        gbc.gridx = 1;
        formPanel.add(clearButton, gbc);

        // Booking table
        String[] columns = {
                "Booking ID",
                "Guest",
                "Room",
                "Check-in",
                "Check-out",
                "Nights",
                "Total Cost (₦)",
                "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable bookingTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(bookingTable);
        Theme.table(bookingTable, scrollPane, "Booking Records");
        Theme.statusColumn(bookingTable, 7);

        JButton cancelButton = new JButton("Cancel Selected Booking");

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );
        buttonPanel.setOpaque(false);
        JButton checkInButton = new JButton("Check In");
        JButton checkOutButton = new JButton("Check Out");

        buttonPanel.add(checkInButton);
        buttonPanel.add(checkOutButton);
        buttonPanel.add(cancelButton);

        JButton deleteButton = new JButton("Delete Selected Booking");
        buttonPanel.add(deleteButton);

        Theme.primary(bookButton);
        Theme.secondary(clearButton);
        Theme.secondary(checkInButton);
        Theme.secondary(checkOutButton);
        Theme.secondary(cancelButton);
        Theme.danger(deleteButton);

        deleteButton.addActionListener(e -> {

            if (bookingTable.getSelectedRow() != -1
                    && JOptionPane.showConfirmDialog(
                            this,
                            "Delete this booking record?",
                            "Confirm Delete",
                            JOptionPane.YES_NO_OPTION
                    ) != JOptionPane.YES_OPTION) {
                return;
            }

            updateSelectedBooking(
                    bookingTable,
                    hotel::removeBooking,
                    "Booking deleted."
            );
        });

        // Layout
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(formPanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Button actions
        bookButton.addActionListener(e -> createBooking());
        clearButton.addActionListener(e -> clearFields());

        cancelButton.addActionListener(e -> updateSelectedBooking(
                bookingTable,
                bookingManager::cancelBooking,
                "Booking cancelled successfully!"
        ));

        checkInButton.addActionListener(e -> updateSelectedBooking(
                bookingTable,
                bookingManager::checkIn,
                "Guest checked in. The room is now BOOKED."
        ));

        checkOutButton.addActionListener(e -> updateSelectedBooking(
                bookingTable,
                bookingManager::checkOut,
                "Guest checked out. The room is now AVAILABLE."
        ));

        refreshData();
    }

    // Add form fields
    private void addFormField(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            String label,
            JComponent field
    ) {

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    // Refresh room, guest and booking information
    public void refreshData() {

        // Bookings whose stay has passed without a check-in are cancelled
        hotel.cancelNoShows(LocalDate.now());

        roomBox.removeAllItems();
        guestBox.removeAllItems();

        for (Room room : hotel.getRooms()) {
            roomBox.addItem(room);
        }

        for (Guest guest : hotel.getGuests()) {
            guestBox.addItem(guest);
        }

        tableModel.setRowCount(0);

        for (Booking booking : bookingManager.getAllBookings()) {
            addBookingToTable(booking);
        }
    }

    // Create a booking
    private void createBooking() {

        Room selectedRoom = (Room) roomBox.getSelectedItem();
        Guest selectedGuest = (Guest) guestBox.getSelectedItem();

        String checkInText = checkInField.getText().trim();
        String checkOutText = checkOutField.getText().trim();

        if (selectedRoom == null || selectedGuest == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please register at least one room and one guest first.",
                    "Booking Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        if (checkInText.isEmpty() || checkOutText.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter both booking dates.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        try {

            LocalDate checkIn = LocalDate.parse(checkInText);
            LocalDate checkOut = LocalDate.parse(checkOutText);

            Booking booking = bookingManager.createBooking(
                    selectedRoom,
                    selectedGuest,
                    checkIn,
                    checkOut
            );

            addBookingToTable(booking);

            JOptionPane.showMessageDialog(
                    this,
                    "Booking created successfully!\n" +
                            "Booking ID: " + booking.getBookingId() +
                            "\nNumber of nights: " + booking.getNumberOfNights() +
                            "\nTotal cost: ₦" +
                            String.format("%,.2f", booking.getTotalCost()),
                    "Booking Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearFields();

        } catch (DateTimeParseException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid date format. Use YYYY-MM-DD.\n" +
                            "Example: 2026-12-15",
                    "Date Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Booking Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Add booking information to the table
    private void addBookingToTable(Booking booking) {

        tableModel.addRow(new Object[]{
                booking.getBookingId(),
                booking.getGuest().getName(),
                booking.getRoom().getRoomNumber(),
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getNumberOfNights(),
                String.format("%,.2f", booking.getTotalCost()),
                booking.getStatus()
        });
    }

    // Apply an action (cancel, check in, check out) to the selected booking
    private void updateSelectedBooking(
            JTable bookingTable,
            Consumer<Booking> action,
            String successMessage
    ) {

        int selectedRow = bookingTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a booking from the table first."
            );

            return;
        }

        Booking booking = hotel.getBookings().get(
                bookingTable.convertRowIndexToModel(selectedRow)
        );

        try {

            action.accept(booking);

            refreshData();

            // Keep the same booking selected (unless it was just deleted)
            if (hotel.getBookings().contains(booking)) {
                bookingTable.setRowSelectionInterval(selectedRow, selectedRow);
            }

            JOptionPane.showMessageDialog(this, successMessage);

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Booking Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Clear form
    private void clearFields() {

        checkInField.setText("");
        checkOutField.setText("");
    }
}
