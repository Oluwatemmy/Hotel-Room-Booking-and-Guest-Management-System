
package hotelmanagement.gui;

import hotelmanagement.model.Room;
import hotelmanagement.model.RoomStatus;
import hotelmanagement.service.Hotel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class RoomPanel extends JPanel {

    private JTextField roomNumberField;
    private JComboBox<String> roomTypeBox;
    private JTextField rateField;

    private DefaultTableModel tableModel;
    private JTable roomTable;

    private final Hotel hotel;

    public RoomPanel(Hotel hotel) {

        this.hotel = hotel;

        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 247, 250));

        // Page title
        JLabel title = new JLabel("Room Management");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 10, 25)
        );

        // Room form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(
                BorderFactory.createTitledBorder("Add New Room")
        );

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        roomNumberField = new JTextField(12);

        roomTypeBox = new JComboBox<>(
                new String[]{"Single", "Double", "Deluxe", "Suite"}
        );

        rateField = new JTextField(12);

        addFormField(formPanel, gbc, 0, "Room Number:", roomNumberField);
        addFormField(formPanel, gbc, 1, "Room Type:", roomTypeBox);
        addFormField(formPanel, gbc, 2, "Nightly Rate (₦):", rateField);

        JButton addButton = new JButton("Add Room");
        JButton clearButton = new JButton("Clear");

        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(addButton, gbc);

        gbc.gridx = 1;
        formPanel.add(clearButton, gbc);

        // Room table
        String[] columns = {
                "Room Number",
                "Room Type",
                "Nightly Rate",
                "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        roomTable = new JTable(tableModel);
        roomTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );
        roomTable.setRowHeight(28);
        roomTable.setFont(new Font("Arial", Font.PLAIN, 14));

        roomTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        JScrollPane scrollPane = new JScrollPane(roomTable);
        scrollPane.setBorder(
                BorderFactory.createTitledBorder("Registered Rooms")
        );

        // Room status buttons
        JButton maintenanceButton = new JButton("Set Maintenance");
        JButton availableButton = new JButton("Mark Available");

        JPanel statusPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 10)
        );
        statusPanel.setBackground(new Color(245, 247, 250));

        statusPanel.add(maintenanceButton);
        statusPanel.add(availableButton);

        JButton deleteButton = new JButton("Delete Room");
        statusPanel.add(deleteButton);
        deleteButton.addActionListener(e -> deleteSelectedRoom());

        // Button actions
        addButton.addActionListener(e -> addRoom());
        clearButton.addActionListener(e -> clearFields());

        maintenanceButton.addActionListener(
                e -> changeRoomStatus(RoomStatus.MAINTENANCE)
        );

        availableButton.addActionListener(
                e -> changeRoomStatus(RoomStatus.AVAILABLE)
        );

        // Layout
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(formPanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(statusPanel, BorderLayout.SOUTH);

        refreshRoomTable();
    }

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

    private void addRoom() {

        String roomNumber = roomNumberField.getText().trim();
        String roomType = (String) roomTypeBox.getSelectedItem();
        String rateText = rateField.getText().trim();

        if (roomNumber.isEmpty() || rateText.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all fields.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        try {

            double rate = Double.parseDouble(rateText);

            if (rate <= 0) {
                throw new IllegalArgumentException(
                        "Nightly rate must be greater than zero."
                );
            }

            // Check for duplicate room numbers
            for (Room room : hotel.getRooms()) {

                if (room.getRoomNumber().equalsIgnoreCase(roomNumber)) {

                    JOptionPane.showMessageDialog(
                            this,
                            "This room number already exists."
                    );

                    return;
                }
            }

            // Create and store room
            Room room = new Room(roomNumber, roomType, rate);

            hotel.addRoom(room);

            refreshRoomTable();

            JOptionPane.showMessageDialog(
                    this,
                    "Room added successfully!"
            );

            clearFields();

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid nightly rate."
            );

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage()
            );
        }
    }

    // Changes the status of the selected room
    private void changeRoomStatus(RoomStatus newStatus) {

        int selectedRow = roomTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a room from the table first."
            );

            return;
        }

        int modelRow = roomTable.convertRowIndexToModel(selectedRow);

        String roomNumber = tableModel.getValueAt(
                modelRow, 0
        ).toString();

        for (Room room : hotel.getRooms()) {

            if (room.getRoomNumber().equals(roomNumber)) {

                // An occupied room is only released by checking out
                if (room.getStatus() == RoomStatus.BOOKED) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Room " + roomNumber + " is occupied. " +
                                    "Check the guest out first."
                    );

                    return;
                }

                if (room.getStatus() == newStatus) {

                    JOptionPane.showMessageDialog(
                            this,
                            "This room already has that status."
                    );

                    return;
                }

                room.setStatus(newStatus);

                refreshRoomTable();

                JOptionPane.showMessageDialog(
                        this,
                        "Room " + roomNumber +
                                " status changed to " + newStatus + "."
                );

                return;
            }
        }
    }

    // Delete the selected room
    private void deleteSelectedRoom() {

        int selectedRow = roomTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a room from the table first."
            );

            return;
        }

        Room room = hotel.getRooms().get(
                roomTable.convertRowIndexToModel(selectedRow)
        );

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Delete room " + room.getRoomNumber() + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            hotel.removeRoom(room);
            refreshRoomTable();

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Delete Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Refreshes the room table
    public void refreshRoomTable() {

        tableModel.setRowCount(0);

        for (Room room : hotel.getRooms()) {

            // A room with a booking covering today is shown as BOOKED
            RoomStatus status = room.getStatus();

            if (status == RoomStatus.AVAILABLE
                    && hotel.isBookedOn(room, LocalDate.now())) {
                status = RoomStatus.BOOKED;
            }

            tableModel.addRow(new Object[]{
                    room.getRoomNumber(),
                    room.getRoomType(),
                    String.format("%,.2f", room.getNightlyRate()),
                    status
            });
        }
    }

    private void clearFields() {

        roomNumberField.setText("");
        roomTypeBox.setSelectedIndex(0);
        rateField.setText("");
    }
}
