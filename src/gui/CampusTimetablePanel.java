package gui;

import service.DBConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * CampusTimetablePanel:
 * Interactive visual schedule matrix and room heatmap.
 * Displays room occupancy across all campus resources with click-to-book functionality.
 */
public class CampusTimetablePanel extends JPanel {

    private LocalDate selectedDate;
    private JLabel dateLabel;
    private JComboBox<String> typeFilterCombo;
    private JTable timetableTable;
    private TimetableModel tableModel;
    private Integer currentTeacherId; // If null, viewed by Admin

    private static final String[] TIME_SLOTS = {
        "09:00 - 10:00",
        "10:00 - 11:00",
        "11:00 - 12:00",
        "12:00 - 13:00",
        "13:00 - 14:00",
        "14:00 - 15:00",
        "15:00 - 16:00",
        "16:00 - 17:00"
    };

    private static class SlotBooking {
        String teacherName;
        String status;

        SlotBooking(String teacherName, String status) {
            this.teacherName = teacherName;
            this.status = status;
        }
    }

    private static class RoomRow {
        int resourceId;
        String name;
        String type;
        int capacity;
        SlotBooking[] slots = new SlotBooking[TIME_SLOTS.length];

        RoomRow(int resourceId, String name, String type, int capacity) {
            this.resourceId = resourceId;
            this.name = name;
            this.type = type;
            this.capacity = capacity;
        }
    }

    public CampusTimetablePanel(Integer teacherId) {
        this.currentTeacherId = teacherId;
        this.selectedDate = LocalDate.now();

        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(16, 20, 16, 20));
        setBackground(ThemeManager.getBackground());

        add(buildControlBar(), BorderLayout.NORTH);
        add(buildTimetableGrid(), BorderLayout.CENTER);
        add(buildLegendBar(), BorderLayout.SOUTH);

        refreshTimetable();

        ThemeManager.addThemeChangeListener(isDark -> {
            setBackground(ThemeManager.getBackground());
            timetableTable.repaint();
        });
    }

    private JPanel buildControlBar() {
        JPanel bar = new JPanel(new BorderLayout(10, 10));
        bar.setOpaque(false);

        // Left: Date Navigation
        JPanel dateNav = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        dateNav.setOpaque(false);

        JButton prevBtn = new JButton("◀ Prev Day");
        prevBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        prevBtn.setFocusPainted(false);
        prevBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        prevBtn.addActionListener(e -> {
            selectedDate = selectedDate.minusDays(1);
            updateDateDisplay();
            refreshTimetable();
        });

        dateLabel = new JLabel();
        dateLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        updateDateDisplay();

        JButton todayBtn = new JButton("Today");
        todayBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        todayBtn.setFocusPainted(false);
        todayBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        todayBtn.addActionListener(e -> {
            selectedDate = LocalDate.now();
            updateDateDisplay();
            refreshTimetable();
        });

        JButton nextBtn = new JButton("Next Day ▶");
        nextBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        nextBtn.setFocusPainted(false);
        nextBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        nextBtn.addActionListener(e -> {
            selectedDate = selectedDate.plusDays(1);
            updateDateDisplay();
            refreshTimetable();
        });

        dateNav.add(prevBtn);
        dateNav.add(todayBtn);
        dateNav.add(nextBtn);
        dateNav.add(Box.createRigidArea(new Dimension(15, 0)));
        dateNav.add(dateLabel);

        // Right: Filter by Room Type & Refresh
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterPanel.setOpaque(false);

        JLabel filterLabel = new JLabel("Filter Type:");
        filterLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        typeFilterCombo = new JComboBox<>(new String[]{"All Types", "Lab", "Classroom", "Seminar Hall", "Conference Room"});
        typeFilterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        typeFilterCombo.addActionListener(e -> refreshTimetable());

        JButton refreshBtn = new JButton("🔄 Refresh");
        refreshBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        refreshBtn.setFocusPainted(false);
        refreshBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshBtn.addActionListener(e -> refreshTimetable());

        filterPanel.add(filterLabel);
        filterPanel.add(typeFilterCombo);
        filterPanel.add(refreshBtn);

        bar.add(dateNav, BorderLayout.WEST);
        bar.add(filterPanel, BorderLayout.EAST);
        return bar;
    }

    private void updateDateDisplay() {
        String formatted = selectedDate.toString();
        if (selectedDate.equals(LocalDate.now())) {
            dateLabel.setText("📅 " + formatted + " (Today)");
        } else {
            dateLabel.setText("📅 " + formatted);
        }
    }

    private JComponent buildTimetableGrid() {
        tableModel = new TimetableModel();
        timetableTable = new JTable(tableModel);
        ThemeManager.applyModernTableStyle(timetableTable);
        timetableTable.setRowHeight(44);

        // Renderer for room column
        timetableTable.getColumnModel().getColumn(0).setPreferredWidth(170);
        timetableTable.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                l.setFont(new Font("Segoe UI", Font.BOLD, 12));
                l.setBorder(new EmptyBorder(0, 10, 0, 10));
                return l;
            }
        });

        // Custom Slot Cell Renderer
        SlotCellRenderer slotRenderer = new SlotCellRenderer();
        for (int i = 1; i <= TIME_SLOTS.length; i++) {
            timetableTable.getColumnModel().getColumn(i).setCellRenderer(slotRenderer);
            timetableTable.getColumnModel().getColumn(i).setPreferredWidth(105);
        }

        // Click on a free slot to book
        timetableTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = timetableTable.rowAtPoint(e.getPoint());
                int col = timetableTable.columnAtPoint(e.getPoint());

                if (row >= 0 && col >= 1 && col <= TIME_SLOTS.length) {
                    RoomRow room = tableModel.getRow(row);
                    int slotIndex = col - 1;
                    SlotBooking booking = room.slots[slotIndex];

                    if (booking == null) {
                        // Free slot clicked!
                        String slotStr = TIME_SLOTS[slotIndex];
                        String[] parts = slotStr.split(" - ");
                        String start = parts[0] + ":00";
                        String end = parts[1] + ":00";

                        int tId = (currentTeacherId != null) ? currentTeacherId : 1;
                        int choice = JOptionPane.showConfirmDialog(
                                CampusTimetablePanel.this,
                                "Slot is FREE!\n\nRoom: " + room.name + " (" + room.type + ")\n" +
                                "Date: " + selectedDate + "\n" +
                                "Time: " + slotStr + "\n\n" +
                                "Would you like to book this slot now?",
                                "Book Campus Resource",
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.QUESTION_MESSAGE
                        );

                        if (choice == JOptionPane.YES_OPTION) {
                            BookingForm form = new BookingForm(tId);
                            form.prefillBooking(room.name, selectedDate.toString(), start, end);
                            form.setVisible(true);
                        }
                    } else {
                        // Occupied slot clicked
                        JOptionPane.showMessageDialog(
                                CampusTimetablePanel.this,
                                "Room: " + room.name + "\n" +
                                "Time: " + TIME_SLOTS[slotIndex] + "\n" +
                                "Reserved by: " + booking.teacherName + "\n" +
                                "Status: " + booking.status,
                                "Slot Reservation Details",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(timetableTable);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.getBorder(), 1, true),
                new EmptyBorder(0, 0, 0, 0)
        ));
        return scrollPane;
    }

    private JPanel buildLegendBar() {
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 6));
        legend.setOpaque(false);

        legend.add(createLegendChip("🟩 Available (Click to Book)", new Color(220, 252, 231), new Color(22, 101, 52)));
        legend.add(createLegendChip("🟧 Pending Approval", new Color(254, 243, 199), new Color(180, 83, 9)));
        legend.add(createLegendChip("🟥 Approved / Reserved", new Color(254, 226, 226), new Color(185, 28, 28)));
        return legend;
    }

    private JPanel createLegendChip(String text, Color bg, Color fg) {
        JPanel chip = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        chip.setBackground(bg);
        chip.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(fg.getRed(), fg.getGreen(), fg.getBlue(), 60), 1, true),
                new EmptyBorder(2, 6, 2, 6)
        ));
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(fg);
        chip.add(lbl);
        return chip;
    }

    public void refreshTimetable() {
        String filter = (String) typeFilterCombo.getSelectedItem();
        List<RoomRow> rows = new ArrayList<>();

        try (Connection con = DBConnection.getConnection()) {
            StringBuilder sql = new StringBuilder("SELECT resource_id, resource_name, resource_type, capacity FROM resources WHERE status = 'AVAILABLE'");
            if (filter != null && !filter.equals("All Types")) {
                sql.append(" AND resource_type = ?");
            }
            sql.append(" ORDER BY resource_type, resource_name");

            PreparedStatement ps = con.prepareStatement(sql.toString());
            if (filter != null && !filter.equals("All Types")) {
                ps.setString(1, filter);
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                rows.add(new RoomRow(
                        rs.getInt("resource_id"),
                        rs.getString("resource_name"),
                        rs.getString("resource_type"),
                        rs.getInt("capacity")
                ));
            }

            // Now load bookings for selected date
            String bSql = "SELECT b.resource_id, b.start_time, b.end_time, b.status, u.name AS teacher_name " +
                          "FROM bookings b " +
                          "LEFT JOIN users u ON b.teacher_id = u.id " +
                          "WHERE b.booking_date = ? AND b.status IN ('PENDING', 'APPROVED')";

            PreparedStatement bps = con.prepareStatement(bSql);
            bps.setString(1, selectedDate.toString());
            ResultSet brs = bps.executeQuery();

            Map<Integer, List<BookingRecord>> bookingsByResource = new HashMap<>();
            while (brs.next()) {
                int rId = brs.getInt("resource_id");
                bookingsByResource.computeIfAbsent(rId, k -> new ArrayList<>()).add(new BookingRecord(
                        brs.getString("start_time"),
                        brs.getString("end_time"),
                        brs.getString("status"),
                        brs.getString("teacher_name") != null ? brs.getString("teacher_name") : "Faculty"
                ));
            }

            // Map into slot matrix
            for (RoomRow r : rows) {
                List<BookingRecord> bList = bookingsByResource.get(r.resourceId);
                if (bList != null) {
                    for (int i = 0; i < TIME_SLOTS.length; i++) {
                        String slotStr = TIME_SLOTS[i];
                        String sStart = slotStr.substring(0, 5) + ":00";
                        String sEnd = slotStr.substring(8, 13) + ":00";

                        for (BookingRecord br : bList) {
                            if (br.startTime.compareTo(sEnd) < 0 && br.endTime.compareTo(sStart) > 0) {
                                r.slots[i] = new SlotBooking(br.teacherName, br.status);
                                break;
                            }
                        }
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        tableModel.setRows(rows);
    }

    private static class BookingRecord {
        String startTime, endTime, status, teacherName;
        BookingRecord(String s, String e, String st, String t) {
            startTime = s; endTime = e; status = st; teacherName = t;
        }
    }

    private static class TimetableModel extends AbstractTableModel {
        private List<RoomRow> rows = new ArrayList<>();
        private final String[] columns;

        TimetableModel() {
            columns = new String[TIME_SLOTS.length + 1];
            columns[0] = "Resource (Cap)";
            System.arraycopy(TIME_SLOTS, 0, columns, 1, TIME_SLOTS.length);
        }

        void setRows(List<RoomRow> r) {
            this.rows = r;
            fireTableDataChanged();
        }

        RoomRow getRow(int idx) {
            return rows.get(idx);
        }

        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int col) { return columns[col]; }

        @Override
        public Object getValueAt(int row, int col) {
            RoomRow r = rows.get(row);
            if (col == 0) {
                return r.name + " (" + r.capacity + ")";
            }
            return r.slots[col - 1];
        }
    }

    private static class SlotCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int col) {
            SlotBooking booking = (SlotBooking) value;
            JLabel label = new JLabel("", SwingConstants.CENTER);
            label.setOpaque(true);
            label.setFont(new Font("Segoe UI", Font.BOLD, 11));

            if (booking == null) {
                label.setText("FREE");
                label.setBackground(new Color(220, 252, 231));
                label.setForeground(new Color(22, 101, 52));
                label.setToolTipText("Slot is available - Click to book");
            } else if ("PENDING".equalsIgnoreCase(booking.status)) {
                label.setText("⏳ " + booking.teacherName);
                label.setBackground(new Color(254, 243, 199));
                label.setForeground(new Color(180, 83, 9));
                label.setToolTipText("Pending Approval - Requested by " + booking.teacherName);
            } else {
                label.setText("🔒 " + booking.teacherName);
                label.setBackground(new Color(254, 226, 226));
                label.setForeground(new Color(185, 28, 28));
                label.setToolTipText("Occupied by " + booking.teacherName);
            }

            label.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(230, 235, 245), 1),
                    new EmptyBorder(2, 4, 2, 4)
            ));
            return label;
        }
    }
}
