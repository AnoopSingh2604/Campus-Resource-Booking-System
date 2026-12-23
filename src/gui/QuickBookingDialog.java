package gui;

import service.BookingService;
import service.DBConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;

/**
 * QuickBookingDialog:
 * Express 1-click booking modal for teachers needing urgent or routine room reservations.
 */
public class QuickBookingDialog extends JDialog {

    private int teacherId;
    private JComboBox<String> typeCombo;
    private JSpinner capacitySpinner;
    private JComboBox<String> timePreferenceCombo;
    private JTextArea previewArea;
    private BookingService bookingService = new BookingService();

    public QuickBookingDialog(JFrame parent, int teacherId) {
        super(parent, "⚡ Express Campus Quick-Book", true);
        this.teacherId = teacherId;

        setSize(460, 480);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(ThemeManager.getBackground());

        add(buildHeader(), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
        add(buildActions(), BorderLayout.SOUTH);

        updatePreview();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(ThemeManager.getPrimary());
        header.setBorder(new EmptyBorder(14, 18, 14, 18));

        JLabel title = new JLabel("⚡ Express Quick-Book Facility");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Fast 1-click reservation finder");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitle.setForeground(ThemeManager.getAccent());

        header.add(title, BorderLayout.WEST);
        header.add(subtitle, BorderLayout.EAST);
        return header;
    }

    private JPanel buildForm() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(16, 20, 12, 20));
        panel.setBackground(ThemeManager.getBackground());

        panel.add(createFieldLabel("Required Facility Type:"));
        typeCombo = new JComboBox<>(new String[]{"Lab", "Classroom", "Seminar Hall", "Conference Room"});
        typeCombo.setMaximumSize(new Dimension(500, 34));
        typeCombo.addActionListener(e -> updatePreview());
        panel.add(typeCombo);
        panel.add(Box.createRigidArea(new Dimension(0, 12)));

        panel.add(createFieldLabel("Minimum Capacity (Students):"));
        capacitySpinner = new JSpinner(new SpinnerNumberModel(35, 10, 300, 5));
        capacitySpinner.setMaximumSize(new Dimension(500, 34));
        capacitySpinner.addChangeListener(e -> updatePreview());
        panel.add(capacitySpinner);
        panel.add(Box.createRigidArea(new Dimension(0, 12)));

        panel.add(createFieldLabel("Time Slot Preference:"));
        timePreferenceCombo = new JComboBox<>(new String[]{
            "Today - Next Available Hour",
            "Today - 10:00 AM to 11:00 AM",
            "Today - 02:00 PM to 03:00 PM",
            "Tomorrow - 10:00 AM to 11:00 AM",
            "Tomorrow - 02:00 PM to 03:00 PM"
        });
        timePreferenceCombo.setMaximumSize(new Dimension(500, 34));
        timePreferenceCombo.addActionListener(e -> updatePreview());
        panel.add(timePreferenceCombo);
        panel.add(Box.createRigidArea(new Dimension(0, 14)));

        panel.add(createFieldLabel("Matched Resource Preview:"));
        previewArea = new JTextArea(4, 30);
        previewArea.setEditable(false);
        previewArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        previewArea.setBackground(new Color(241, 245, 249));
        previewArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 235), 1, true),
                new EmptyBorder(8, 10, 8, 10)
        ));
        panel.add(previewArea);

        return panel;
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(ThemeManager.getTextSecondary());
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setBorder(new EmptyBorder(0, 0, 4, 0));
        return lbl;
    }

    private JPanel buildActions() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
        actions.setBackground(ThemeManager.getBackground());

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cancelBtn.addActionListener(e -> dispose());

        JButton confirmBtn = ThemeManager.createPrimaryButton("🚀 Confirm & Reserve Now");
        confirmBtn.addActionListener(e -> executeQuickBooking());

        actions.add(cancelBtn);
        actions.add(confirmBtn);
        return actions;
    }

    private static class MatchedSlot {
        int resourceId;
        String resourceName;
        String date;
        String startTime;
        String endTime;
    }

    private MatchedSlot findMatch() {
        String type = (String) typeCombo.getSelectedItem();
        int minCap = (Integer) capacitySpinner.getValue();
        String pref = (String) timePreferenceCombo.getSelectedItem();

        LocalDate targetDate = LocalDate.now();
        String start = "10:00:00";
        String end = "11:00:00";

        if (pref.contains("Tomorrow")) {
            targetDate = targetDate.plusDays(1);
        }

        if (pref.contains("02:00 PM")) {
            start = "14:00:00";
            end = "15:00:00";
        } else if (pref.contains("Next Available")) {
            int currentHour = java.time.LocalTime.now().getHour();
            int nextHour = Math.max(9, currentHour + 1);
            if (nextHour >= 17) {
                targetDate = targetDate.plusDays(1);
                nextHour = 9;
            }
            start = String.format("%02d:00:00", nextHour);
            end = String.format("%02d:00:00", nextHour + 1);
        }

        try (Connection con = DBConnection.getConnection()) {
            String q = "SELECT resource_id, resource_name, capacity FROM resources " +
                       "WHERE status = 'AVAILABLE' AND resource_type = ? AND capacity >= ? " +
                       "ORDER BY capacity ASC LIMIT 5";
            PreparedStatement ps = con.prepareStatement(q);
            ps.setString(1, type);
            ps.setInt(2, minCap);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                int rId = rs.getInt("resource_id");
                if (bookingService.isAvailable(rId, targetDate.toString(), start, end)) {
                    MatchedSlot m = new MatchedSlot();
                    m.resourceId = rId;
                    m.resourceName = rs.getString("resource_name") + " (Cap: " + rs.getInt("capacity") + ")";
                    m.date = targetDate.toString();
                    m.startTime = start;
                    m.endTime = end;
                    return m;
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private void updatePreview() {
        MatchedSlot m = findMatch();
        if (m != null) {
            previewArea.setText("✅ Found Ideal Match:\n" +
                    "• Room: " + m.resourceName + "\n" +
                    "• Date: " + m.date + "\n" +
                    "• Slot: " + m.startTime.substring(0, 5) + " - " + m.endTime.substring(0, 5) + "\n" +
                    "Ready to reserve immediately with 1-click.");
        } else {
            previewArea.setText("⚠️ No vacant room directly matching this criteria.\n" +
                    "Try selecting 'Tomorrow' or adjusting capacity.");
        }
    }

    private void executeQuickBooking() {
        MatchedSlot m = findMatch();
        if (m == null) {
            JOptionPane.showMessageDialog(this, "No matching room available for this time preference.", "No Match", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            boolean success = bookingService.createBooking(teacherId, m.resourceId, m.date, m.startTime, m.endTime);
            if (success) {
                JOptionPane.showMessageDialog(this,
                        "🎉 Quick Booking Submitted Successfully!\n\n" +
                        "Resource: " + m.resourceName + "\n" +
                        "Date: " + m.date + " (" + m.startTime.substring(0, 5) + " - " + m.endTime.substring(0, 5) + ")\n" +
                        "Status: PENDING Admin Approval",
                        "Booking Request Sent",
                        JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Could not complete booking. Please try another slot.", "Booking Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
