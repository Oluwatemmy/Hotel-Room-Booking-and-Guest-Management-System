
package hotelmanagement.gui;

import hotelmanagement.model.Guest;
import hotelmanagement.service.Hotel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class GuestPanel extends JPanel {

    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;

    private DefaultTableModel tableModel;

    private final Hotel hotel;

    public GuestPanel(Hotel hotel) {

        this.hotel = hotel;

        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 247, 250));

        // Page title
        JLabel title = new JLabel("Guest Management");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 10, 25)
        );

        // Guest registration form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(
                BorderFactory.createTitledBorder("Register New Guest")
        );

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        nameField = new JTextField(15);
        emailField = new JTextField(15);
        phoneField = new JTextField(15);

        addFormField(formPanel, gbc, 0, "Full Name:", nameField);
        addFormField(formPanel, gbc, 1, "Email Address:", emailField);
        addFormField(formPanel, gbc, 2, "Phone Number:", phoneField);

        JButton registerButton = new JButton("Register Guest");
        JButton clearButton = new JButton("Clear");

        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(registerButton, gbc);

        gbc.gridx = 1;
        formPanel.add(clearButton, gbc);

        // Guest table
        String[] columns = {
                "Guest ID",
                "Full Name",
                "Email Address",
                "Phone Number"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable guestTable = new JTable(tableModel);
        guestTable.setRowHeight(28);
        guestTable.setFont(new Font("Arial", Font.PLAIN, 14));

        guestTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        JScrollPane scrollPane = new JScrollPane(guestTable);
        scrollPane.setBorder(
                BorderFactory.createTitledBorder("Registered Guests")
        );

        // Button actions
        registerButton.addActionListener(e -> registerGuest());
        clearButton.addActionListener(e -> clearFields());

        // Layout
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(formPanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        JButton deleteButton = new JButton("Delete Selected Guest");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        buttonPanel.add(deleteButton);

        add(buttonPanel, BorderLayout.SOUTH);

        deleteButton.addActionListener(e -> deleteSelectedGuest(guestTable));

        refreshTable();
    }

    // Reload the table from the shared Hotel object
    private void refreshTable() {

        tableModel.setRowCount(0);

        for (Guest guest : hotel.getGuests()) {
            tableModel.addRow(new Object[]{
                    guest.getGuestId(),
                    guest.getName(),
                    guest.getEmail(),
                    guest.getPhone()
            });
        }
    }

    // Delete the selected guest
    private void deleteSelectedGuest(JTable guestTable) {

        int selectedRow = guestTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a guest from the table first."
            );

            return;
        }

        Guest guest = hotel.getGuests().get(
                guestTable.convertRowIndexToModel(selectedRow)
        );

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Delete guest " + guest.getName() + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            hotel.removeGuest(guest);
            refreshTable();

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Delete Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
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

    // Register a new guest
    private void registerGuest() {

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all fields.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        // Validate email
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid email address.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        // Validate phone number
        if (!phone.matches("\\+?[0-9]{7,15}")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid phone number.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        // Generate guest ID
        try {

            String guestId = hotel.nextGuestId();

            Guest guest = new Guest(
                    guestId,
                    name,
                    email,
                    phone
            );

            // Store guest in shared Hotel object
            hotel.addGuest(guest);

            refreshTable();

            JOptionPane.showMessageDialog(
                    this,
                    "Guest registered successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearFields();

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Registration Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void clearFields() {

        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
    }
}

