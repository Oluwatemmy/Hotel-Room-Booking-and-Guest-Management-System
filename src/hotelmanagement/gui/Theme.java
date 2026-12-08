package hotelmanagement.gui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

// One place for the colours, fonts and component styling shared by
// every screen, so the whole application looks the same
final class Theme {

    static final Color BACKGROUND = new Color(246, 247, 249);
    static final Color SURFACE = Color.WHITE;
    static final Color BORDER = new Color(225, 228, 232);
    static final Color TEXT = new Color(31, 41, 55);
    static final Color MUTED = new Color(107, 114, 128);
    static final Color ACCENT = new Color(37, 99, 235);
    static final Color SUCCESS = new Color(21, 128, 61);
    static final Color WARNING = new Color(180, 83, 9);
    static final Color DANGER = new Color(185, 28, 28);
    static final Color SIDEBAR = new Color(17, 24, 39);
    static final Color SIDEBAR_ACTIVE = new Color(55, 65, 81);
    static final Color SIDEBAR_TEXT = new Color(209, 213, 219);
    static final Color SELECTION = new Color(219, 234, 254);

    private Theme() {
    }

    static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    // Default fonts for standard components and dialogs.
    // Must run before any screen is created
    static void apply() {

        Font plain = font(Font.PLAIN, 13);

        UIManager.put("Label.font", plain);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("TextField.font", plain);
        UIManager.put("ComboBox.font", plain);
        UIManager.put("Button.font", font(Font.BOLD, 13));
        UIManager.put("OptionPane.messageFont", plain);
        UIManager.put("OptionPane.buttonFont", plain);

        // Text fields: thin outline with room around the text
        UIManager.put("TextField.border", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(5, 7, 5, 7)
        ));
    }

    // Page heading
    static void title(JLabel label) {
        label.setFont(font(Font.BOLD, 24));
        label.setForeground(TEXT);
        label.setBorder(BorderFactory.createEmptyBorder(20, 0, 12, 0));
    }

    // Margin around the content of a screen
    static Border pagePadding() {
        return BorderFactory.createEmptyBorder(0, 25, 20, 25);
    }

    // Thin outline with a small heading, used around forms and tables
    static Border card(String heading) {

        TitledBorder titled = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER),
                heading
        );
        titled.setTitleFont(font(Font.BOLD, 12));
        titled.setTitleColor(MUTED);

        return BorderFactory.createCompoundBorder(
                titled,
                BorderFactory.createEmptyBorder(4, 8, 8, 8)
        );
    }

    // Main action of a form
    static void primary(JButton button) {
        button(button, ACCENT, Color.WHITE, ACCENT);
    }

    // Ordinary action
    static void secondary(JButton button) {
        button(button, SURFACE, TEXT, BORDER);
    }

    // Action that removes something
    static void danger(JButton button) {
        button(button, SURFACE, DANGER, BORDER);
    }

    private static void button(
            JButton button,
            Color background,
            Color foreground,
            Color outline
    ) {

        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(outline),
                BorderFactory.createEmptyBorder(7, 16, 7, 16)
        ));
    }

    static void table(JTable table, JScrollPane scrollPane, String heading) {

        table.setRowHeight(30);
        table.setFont(font(Font.PLAIN, 13));
        table.setForeground(TEXT);
        table.setGridColor(BORDER);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.getTableHeader().setFont(font(Font.BOLD, 12));
        table.getTableHeader().setForeground(MUTED);
        table.getTableHeader().setBackground(BACKGROUND);
        table.getTableHeader().setReorderingAllowed(false);

        // Flat, left-aligned column headings
        DefaultTableCellRenderer header = new DefaultTableCellRenderer();
        header.setBackground(BACKGROUND);
        header.setBorder(BorderFactory.createEmptyBorder(8, 2, 8, 2));
        table.getTableHeader().setDefaultRenderer(header);

        scrollPane.setBorder(card(heading));
        scrollPane.setBackground(SURFACE);
        scrollPane.getViewport().setBackground(SURFACE);
    }

    // Colours a status column so a room's or booking's state is
    // readable at a glance
    static void statusColumn(JTable table, int column) {

        table.getColumnModel().getColumn(column).setCellRenderer(
                new DefaultTableCellRenderer() {
                    @Override
                    public Component getTableCellRendererComponent(
                            JTable table,
                            Object value,
                            boolean isSelected,
                            boolean hasFocus,
                            int row,
                            int column
                    ) {
                        super.getTableCellRendererComponent(
                                table, value, isSelected, hasFocus,
                                row, column
                        );

                        setFont(font(Font.BOLD, 12));
                        setForeground(statusColor(String.valueOf(value)));

                        return this;
                    }
                }
        );
    }

    private static Color statusColor(String status) {

        switch (status) {
            case "AVAILABLE":
            case "CHECKED_IN":
                return SUCCESS;
            case "BOOKED":
            case "CONFIRMED":
                return ACCENT;
            case "MAINTENANCE":
                return WARNING;
            case "CANCELLED":
                return DANGER;
            default:
                return MUTED;
        }
    }
}
