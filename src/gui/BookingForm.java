package gui;

import ai.RoomRecommender;
import service.BookingService;
import service.DBConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.sql.*;
import java.time.LocalDate;
import java.util.List;

public class BookingForm extends JFrame {

    private JComboBox<String> resourceDropdown;
    private JTextField attendeesField;
    private JTextField dateField;
    private JComboBox<String> timeSlotCombo;
    private JTextField customStartTimeField;
    private JTextField customEndTimeField;
    private JPanel customTimePanel;
    private JLabel conflictStatusLabel;
    private JPanel suggestionPanel;
    private int teacherId;

    private BookingService bookingService = new BookingService();
    private RoomRecommender roomRecommender = new RoomRecommender();

    private static final String[] PRESET_SLOTS = {
        "09:00 - 10:00",
        "10:00 - 11:00",
        "11:00 - 12:00",
        "12:00 - 13:00",
        "13:00 - 14:00",
        "14:00 - 15:00",
        "15:00 - 16:00",
        "16:00 - 17:00",
        "Custom Time..."
    };

    public BookingForm(int teacherId) {
        this.teacherId = teacherId;

        setTitle("📅 Book Campus Resource");
        setSize(520, 560);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(ThemeManager.getBackground());
        setLayout(new BorderLayout(10, 10));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildFormPanel(), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        checkRealtimeConflict();
    }

    public void prefillBooking(String roomName, String date, String startTime, String endTime) {
        for (int i = 0; i < resourceDropdown.getItemCount(); i++) {
            if (resourceDropdown.getItemAt(i).contains(roomName)) {
                resourceDropdown.setSelectedIndex(i);
                break;
            }
        }
        dateField.setText(date);

        String slot = startTime.substring(0, 5) + " - " + endTime.substring(0, 5);
        boolean found = false;
        for (int i = 0; i < timeSlotCombo.getItemCount(); i++) {
            if (timeSlotCombo.getItemAt(i).equals(slot)) {
                timeSlotCombo.setSelectedIndex(i);
                found = true;
                break;
            }
        }
        if (!found) {
            timeSlotCombo.setSelectedItem("Custom Time...");
            customStartTimeField.setText(startTime);
            customEndTimeField.setText(endTime);
        }
        checkRealtimeConflict();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(ThemeManager.getPrimary());
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("📅 New Campus Booking Request");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Real-time Clash Prevention & AI Fit");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitle.setForeground(ThemeManager.getAccent());

        header.add(title, BorderLayout.WEST);
        header.add(subtitle, BorderLayout.EAST);
        return header;
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(ThemeManager.getBackground());
        form.setBorder(new EmptyBorder(16, 24, 10, 24));

        // Resource Dropdown
        form.add(createFieldLabel("Select Campus Facility / Room:"));
        resourceDropdown = new JComboBox<>();
        resourceDropdown.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        resourceDropdown.setMaximumSize(new Dimension(500, 36));
        loadResources();
        resourceDropdown.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) checkRealtimeConflict();
        });
        form.add(resourceDropdown);
        form.add(Box.createRigidArea(new Dimension(0, 10)));

        // Expected Attendees & AI Auto-Match Row
        JPanel attendeeRow = new JPanel(new BorderLayout(10, 0));
        attendeeRow.setOpaque(false);
        attendeeRow.setMaximumSize(new Dimension(500, 36));

        attendeesField = new JTextField("40");
        attendeesField.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JButton aiAutoMatchBtn = new JButton("⚡ AI Auto-Match");
        aiAutoMatchBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        aiAutoMatchBtn.setBackground(new Color(59, 130, 246));
        aiAutoMatchBtn.setForeground(Color.WHITE);
        aiAutoMatchBtn.setFocusPainted(false);
        aiAutoMatchBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        aiAutoMatchBtn.addActionListener(e -> runAIAutoMatch());

        attendeeRow.add(attendeesField, BorderLayout.CENTER);
        attendeeRow.add(aiAutoMatchBtn, BorderLayout.EAST);

        form.add(createFieldLabel("Expected Students / Attendees:"));
        form.add(attendeeRow);
        form.add(Box.createRigidArea(new Dimension(0, 10)));

        // Date Field
        form.add(createFieldLabel("Reservation Date (YYYY-MM-DD):"));
        dateField = new JTextField(LocalDate.now().toString());
        dateField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        dateField.setMaximumSize(new Dimension(500, 36));
        dateField.addActionListener(e -> checkRealtimeConflict());
        form.add(dateField);
        form.add(Box.createRigidArea(new Dimension(0, 10)));

        // Time Slot Dropdown
        form.add(createFieldLabel("Time Slot:"));
        timeSlotCombo = new JComboBox<>(PRESET_SLOTS);
        timeSlotCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        timeSlotCombo.setMaximumSize(new Dimension(500, 36));
        timeSlotCombo.setSelectedIndex(1); // 10:00 - 11:00
        timeSlotCombo.addActionListener(e -> {
            boolean isCustom = "Custom Time...".equals(timeSlotCombo.getSelectedItem());
            customTimePanel.setVisible(isCustom);
            checkRealtimeConflict();
        });
        form.add(timeSlotCombo);

        // Custom Time Panel (hidden by default)
        customTimePanel = new JPanel(new GridLayout(1, 2, 10, 0));
        customTimePanel.setOpaque(false);
        customTimePanel.setMaximumSize(new Dimension(500, 36));
        customStartTimeField = new JTextField("10:00:00");
        customEndTimeField = new JTextField("11:00:00");
        customTimePanel.add(customStartTimeField);
        customTimePanel.add(customEndTimeField);
        customTimePanel.setVisible(false);
        form.add(customTimePanel);
        form.add(Box.createRigidArea(new Dimension(0, 12)));

        // Real-time Clash / Conflict Status Banner
        conflictStatusLabel = new JLabel("Checking availability...");
        conflictStatusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        conflictStatusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(conflictStatusLabel);
        form.add(Box.createRigidArea(new Dimension(0, 6)));

        // Smart Conflict Suggestions Panel
        suggestionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        suggestionPanel.setOpaque(false);
        suggestionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(suggestionPanel);

        return form;
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(ThemeManager.getTextSecondary());
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setBorder(new EmptyBorder(0, 0, 4, 0));
        return lbl;
    }

    private JPanel buildBottomPanel() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 16));
        bottom.setBackground(ThemeManager.getBackground());

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cancelBtn.addActionListener(e -> dispose());

        JButton submitBtn = ThemeManager.createPrimaryButton("Submit Booking Request");
        submitBtn.addActionListener(e -> submitBooking());

        bottom.add(cancelBtn);
        bottom.add(submitBtn);
        return bottom;
    }

    private void loadResources() {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT resource_id, resource_name, resource_type, capacity FROM resources WHERE status = 'AVAILABLE' ORDER BY resource_name")) {
            while (rs.next()) {
                resourceDropdown.addItem(rs.getInt("resource_id") + " - " +
                        rs.getString("resource_name") + " (" + rs.getString("resource_type") + ", Cap: " + rs.getInt("capacity") + ")");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private int getSelectedResourceId() {
        String item = (String) resourceDropdown.getSelectedItem();
        if (item == null) return -1;
        try {
            return Integer.parseInt(item.split(" - ")[0]);
        } catch (Exception e) {
            return -1;
        }
    }

    private String[] getTimes() {
        String slot = (String) timeSlotCombo.getSelectedItem();
        if ("Custom Time...".equals(slot)) {
            return new String[]{customStartTimeField.getText().trim(), customEndTimeField.getText().trim()};
        }
        if (slot != null && slot.contains(" - ")) {
            String[] p = slot.split(" - ");
            return new String[]{p[0] + ":00", p[1] + ":00"};
        }
        return new String[]{"10:00:00", "11:00:00"};
    }

    private void checkRealtimeConflict() {
        int rId = getSelectedResourceId();
        if (rId == -1) return;

        String date = dateField.getText().trim();
        String[] times = getTimes();

        suggestionPanel.removeAll();

        try {
            BookingService.ConflictInfo conflict = bookingService.getConflictDetails(rId, date, times[0], times[1]);

            if (conflict.hasConflict) {
                conflictStatusLabel.setText("⚠️ Conflict: Occupied by " + conflict.teacherName + " (" + conflict.startTime.substring(0, 5) + " - " + conflict.endTime.substring(0, 5) + ")");
                conflictStatusLabel.setForeground(new Color(220, 38, 38));

                JButton altTimesBtn = new JButton("💡 Alternate Times");
                altTimesBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
                altTimesBtn.addActionListener(e -> showAlternateSlots(rId, date));

                JButton altRoomsBtn = new JButton("🏢 Alternate Rooms");
                altRoomsBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
                altRoomsBtn.addActionListener(e -> showAlternateRooms(date, times[0], times[1]));

                suggestionPanel.add(altTimesBtn);
                suggestionPanel.add(altRoomsBtn);

            } else {
                conflictStatusLabel.setText("✅ Facility is Free & Available for this slot");
                conflictStatusLabel.setForeground(new Color(22, 101, 52));
            }
        } catch (Exception ex) {
            conflictStatusLabel.setText("Ready to book");
            conflictStatusLabel.setForeground(Color.GRAY);
        }

        suggestionPanel.revalidate();
        suggestionPanel.repaint();
    }

    private void showAlternateSlots(int resourceId, String date) {
        List<BookingService.AlternativeSlot> slots = bookingService.findAlternativeSlots(resourceId, date);
        if (slots.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No free slots available for this room today. Try another room or date.", "No Alternate Slots", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String[] options = new String[slots.size()];
        for (int i = 0; i < slots.size(); i++) {
            options[i] = slots.get(i).toString();
        }

        String picked = (String) JOptionPane.showInputDialog(
                this,
                "Select an alternative open slot for this room:",
                "Open Slots Today",
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );

        if (picked != null) {
            for (int i = 0; i < timeSlotCombo.getItemCount(); i++) {
                if (timeSlotCombo.getItemAt(i).equals(picked)) {
                    timeSlotCombo.setSelectedIndex(i);
                    break;
                }
            }
            checkRealtimeConflict();
        }
    }

    private void showAlternateRooms(String date, String start, String end) {
        int cap = 40;
        try { cap = Integer.parseInt(attendeesField.getText().trim()); } catch (Exception ignored) {}

        List<BookingService.ResourceInfo> rooms = bookingService.findAlternativeRooms("Any", cap, date, start, end);
        if (rooms.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No other rooms available at this time slot.", "No Alternatives", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String[] options = new String[rooms.size()];
        for (int i = 0; i < rooms.size(); i++) {
            BookingService.ResourceInfo r = rooms.get(i);
            options[i] = r.name + " (" + r.type + ", Cap: " + r.capacity + ")";
        }

        String picked = (String) JOptionPane.showInputDialog(
                this,
                "Select an alternative room free at " + start.substring(0, 5) + " - " + end.substring(0, 5) + ":",
                "Available Alternative Rooms",
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );

        if (picked != null) {
            String roomName = picked.split(" \\(")[0];
            for (int i = 0; i < resourceDropdown.getItemCount(); i++) {
                if (resourceDropdown.getItemAt(i).contains(roomName)) {
                    resourceDropdown.setSelectedIndex(i);
                    break;
                }
            }
            checkRealtimeConflict();
        }
    }

    private void runAIAutoMatch() {
        int attendees = 40;
        try {
            attendees = Integer.parseInt(attendeesField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number of attendees.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String date = dateField.getText().trim();
        String[] times = getTimes();

        List<RoomRecommender.Recommendation> recs = roomRecommender.recommendRooms(teacherId, "Any", attendees, date, times[0], times[1]);

        if (recs.isEmpty()) {
            JOptionPane.showMessageDialog(this, "AI could not find an available room for " + attendees + " attendees.", "No Match", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        RoomRecommender.Recommendation top = recs.get(0);
        for (int i = 0; i < resourceDropdown.getItemCount(); i++) {
            if (resourceDropdown.getItemAt(i).contains(top.getResourceName())) {
                resourceDropdown.setSelectedIndex(i);
                break;
            }
        }

        JOptionPane.showMessageDialog(this,
                "🤖 AI Recommendation:\n" +
                "• Selected: " + top.getResourceName() + " (" + top.getResourceType() + ")\n" +
                "• Match Score: " + top.getMatchScore() + "%\n" +
                "• Reasoning: " + String.join(", ", top.getReasons()),
                "AI Auto-Match Applied",
                JOptionPane.INFORMATION_MESSAGE);

        checkRealtimeConflict();
    }

    private void submitBooking() {
        int resourceId = getSelectedResourceId();
        if (resourceId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a valid resource.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String date = dateField.getText().trim();
        String[] times = getTimes();

        try {
            boolean success = bookingService.createBooking(teacherId, resourceId, date, times[0], times[1]);
            if (success) {
                JOptionPane.showMessageDialog(this, "🎉 Booking request submitted successfully!\nStatus: PENDING Admin Approval.", "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Could not book: Room is already booked or conflicting.", "Booking Failed", JOptionPane.ERROR_MESSAGE);
                checkRealtimeConflict();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}