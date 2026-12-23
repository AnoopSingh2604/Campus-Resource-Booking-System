package gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import ai.AIDataSeeder;
import ai.BookingRiskDetector;
import service.DBConnection;
import java.awt.*;
import java.sql.*;
import java.io.FileWriter;
import java.io.IOException;

public class AdminDashboard extends JFrame {

    private String adminName;

    private CardLayout cardLayout;
    private JPanel mainContent;

    private static final String HOME_PANEL = "HOME";
    private static final String REQUESTS_PANEL = "REQUESTS";
    private static final String TIMETABLE_PANEL = "TIMETABLE";
    private static final String ALL_BOOKINGS_PANEL = "ALL_BOOKINGS";
    private static final String MANAGE_RESOURCES_PANEL = "MANAGE_RESOURCES";
    private static final String AI_ANALYTICS_PANEL = "AI_ANALYTICS";
    private static final String AI_ML_HUB_PANEL = "AI_ML_HUB";

    private JTable requestsTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> requestsSorter;

    private JTable allBookingsTable;
    private DefaultTableModel allBookingsModel;
    private TableRowSorter<DefaultTableModel> allBookingsSorter;

    private JTable resourcesTable;
    private DefaultTableModel resourcesModel;
    private TableRowSorter<DefaultTableModel> resourcesSorter;

    private JPanel homeStatsPanel;
    private AIAnalyticsPanel aiAnalyticsPanel;
    private AIMLHubPanel aimlHubPanel;
    private CampusTimetablePanel timetablePanel;
    private BookingRiskDetector riskDetector = new BookingRiskDetector();

    public AdminDashboard(String adminName) {
        this.adminName = adminName;

        AIDataSeeder.seedIfNeeded();

        setTitle("Campus Admin Portal - " + adminName);
        setSize(1080, 720);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(ThemeManager.getBackground());

        add(buildHeaderPanel(), BorderLayout.NORTH);
        add(buildSideMenu(), BorderLayout.WEST);

        cardLayout = new CardLayout();
        mainContent = new JPanel(cardLayout);
        mainContent.setBackground(ThemeManager.getBackground());

        mainContent.add(buildHomePanel(), HOME_PANEL);
        mainContent.add(buildRequestsPanel(), REQUESTS_PANEL);

        timetablePanel = new CampusTimetablePanel(null);
        mainContent.add(timetablePanel, TIMETABLE_PANEL);

        mainContent.add(buildAllBookingsPanel(), ALL_BOOKINGS_PANEL);
        mainContent.add(buildManageResourcesPanel(), MANAGE_RESOURCES_PANEL);

        aiAnalyticsPanel = new AIAnalyticsPanel();
        mainContent.add(aiAnalyticsPanel, AI_ANALYTICS_PANEL);

        aimlHubPanel = new AIMLHubPanel();
        mainContent.add(aimlHubPanel, AI_ML_HUB_PANEL);

        add(mainContent, BorderLayout.CENTER);

        cardLayout.show(mainContent, HOME_PANEL);

        ThemeManager.addThemeChangeListener(isDark -> {
            getContentPane().setBackground(ThemeManager.getBackground());
            mainContent.setBackground(ThemeManager.getBackground());
            repaint();
        });
    }

    // ===================== HEADER =====================
    private JPanel buildHeaderPanel() {
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(ThemeManager.getPrimary());
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setBorder(new EmptyBorder(14, 22, 14, 22));

        JLabel titleLabel = new JLabel("🏫  Graphic Era Hill University • Campus Admin Portal");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        titleLabel.setForeground(Color.WHITE);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightPanel.setOpaque(false);

        JLabel userLabel = new JLabel("Admin: " + adminName);
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        userLabel.setForeground(ThemeManager.getAccent());

        JButton themeBtn = ThemeManager.createThemeToggleButton(this);

        rightPanel.add(userLabel);
        rightPanel.add(themeBtn);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(rightPanel, BorderLayout.EAST);
        return headerPanel;
    }

    // ===================== SIDE MENU =====================
    private JPanel buildSideMenu() {
        JPanel sideMenu = new JPanel();
        sideMenu.setBackground(ThemeManager.getSurface());
        sideMenu.setLayout(new BoxLayout(sideMenu, BoxLayout.Y_AXIS));
        sideMenu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, ThemeManager.getBorder()),
                new EmptyBorder(16, 10, 16, 10)
        ));
        sideMenu.setPreferredSize(new Dimension(215, 0));

        JButton homeBtn = createMenuButton("🏠 Home Overview");
        JButton timetableBtn = createMenuButton("📅 Campus Timetable");
        JButton requestsBtn = createMenuButton("📋 Pending Requests");
        JButton aimlHubBtn = createMenuButton("🤖 AI/ML Command Hub");
        JButton aiAnalyticsBtn = createMenuButton("🧠 AI & Demand Forecast");
        JButton aiChatBtn = createMenuButton("💬 Campus AI Assistant");
        JButton allBookingsBtn = createMenuButton("📑 Booking History");
        JButton manageResourcesBtn = createMenuButton("🏢 Campus Facilities");
        JButton addTeacherBtn = createMenuButton("👤 Add Faculty User");
        JButton addResourceBtn = createMenuButton("➕ Add Facility");
        JButton exportBtn = createMenuButton("📥 Export CSV Report");

        JButton logoutBtn = createMenuButton("🚪 Logout Session");
        logoutBtn.setBackground(new Color(185, 28, 28));

        sideMenu.add(homeBtn);
        sideMenu.add(Box.createRigidArea(new Dimension(0, 6)));
        sideMenu.add(timetableBtn);
        sideMenu.add(Box.createRigidArea(new Dimension(0, 6)));
        sideMenu.add(requestsBtn);
        sideMenu.add(Box.createRigidArea(new Dimension(0, 6)));
        sideMenu.add(aimlHubBtn);
        sideMenu.add(Box.createRigidArea(new Dimension(0, 6)));
        sideMenu.add(aiAnalyticsBtn);
        sideMenu.add(Box.createRigidArea(new Dimension(0, 6)));
        sideMenu.add(aiChatBtn);
        sideMenu.add(Box.createRigidArea(new Dimension(0, 6)));
        sideMenu.add(allBookingsBtn);
        sideMenu.add(Box.createRigidArea(new Dimension(0, 6)));
        sideMenu.add(manageResourcesBtn);
        sideMenu.add(Box.createRigidArea(new Dimension(0, 6)));
        sideMenu.add(addTeacherBtn);
        sideMenu.add(Box.createRigidArea(new Dimension(0, 6)));
        sideMenu.add(addResourceBtn);
        sideMenu.add(Box.createRigidArea(new Dimension(0, 6)));
        sideMenu.add(exportBtn);
        sideMenu.add(Box.createVerticalGlue());
        sideMenu.add(logoutBtn);

        homeBtn.addActionListener(e -> {
            cardLayout.show(mainContent, HOME_PANEL);
            loadDashboardStats();
        });

        timetableBtn.addActionListener(e -> {
            cardLayout.show(mainContent, TIMETABLE_PANEL);
            timetablePanel.refreshTimetable();
        });

        requestsBtn.addActionListener(e -> {
            cardLayout.show(mainContent, REQUESTS_PANEL);
            loadPendingRequests();
        });

        aimlHubBtn.addActionListener(e -> {
            cardLayout.show(mainContent, AI_ML_HUB_PANEL);
            aimlHubPanel.refreshAllMLData();
        });

        aiAnalyticsBtn.addActionListener(e -> {
            cardLayout.show(mainContent, AI_ANALYTICS_PANEL);
            aiAnalyticsPanel.refreshData();
        });

        aiChatBtn.addActionListener(e -> {
            AIAssistantDialog dialog = new AIAssistantDialog(this, 1, "ADMIN");
            dialog.setVisible(true);
        });

        allBookingsBtn.addActionListener(e -> {
            cardLayout.show(mainContent, ALL_BOOKINGS_PANEL);
            loadAllBookings();
        });

        manageResourcesBtn.addActionListener(e -> {
            cardLayout.show(mainContent, MANAGE_RESOURCES_PANEL);
            loadResourcesForManagement();
        });

        addTeacherBtn.addActionListener(e -> {
            AddTeacherDialog dialog = new AddTeacherDialog(this);
            dialog.setVisible(true);
        });

        addResourceBtn.addActionListener(e -> {
            AddResourceDialog dialog = new AddResourceDialog(this);
            dialog.setVisible(true);
            loadResourcesForManagement();
        });

        exportBtn.addActionListener(e -> exportReportToCSV());

        logoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to log out?", "Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new Login().setVisible(true);
            }
        });

        return sideMenu;
    }

    private JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(195, 38));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(ThemeManager.getSurface());
        button.setForeground(ThemeManager.getTextPrimary());
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(8, 14, 8, 14));
        return button;
    }

    // ===================== HOME PANEL =====================
    private JPanel buildHomePanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(ThemeManager.getBackground());
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Welcome Header
        JPanel welcomeRow = new JPanel(new BorderLayout());
        welcomeRow.setOpaque(false);

        JLabel welcome = new JLabel(
            "<html><span style='font-size:18pt; font-weight:bold;'>Welcome back, " + adminName + " 👋</span><br>"
            + "<span style='font-size:10pt; color:#64748B;'>Campus infrastructure & resource scheduling intelligence dashboard</span></html>"
        );
        welcomeRow.add(welcome, BorderLayout.WEST);
        panel.add(welcomeRow, BorderLayout.NORTH);

        // Center: Stats Cards + Quick Actions
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);

        homeStatsPanel = new JPanel(new GridLayout(1, 5, 14, 0));
        homeStatsPanel.setOpaque(false);
        homeStatsPanel.setMaximumSize(new Dimension(2000, 105));

        homeStatsPanel.add(createModernStatCard("Total Bookings", "...", "📑", new Color(37, 99, 235)));
        homeStatsPanel.add(createModernStatCard("Pending Requests", "...", "⏳", new Color(217, 119, 6)));
        homeStatsPanel.add(createModernStatCard("Approved", "...", "✅", new Color(22, 101, 52)));
        homeStatsPanel.add(createModernStatCard("Available Facilities", "...", "🏢", new Color(13, 148, 136)));
        homeStatsPanel.add(createModernStatCard("Faculty Users", "...", "👥", new Color(126, 34, 206)));

        center.add(homeStatsPanel);
        center.add(Box.createRigidArea(new Dimension(0, 20)));

        // Quick Command Shortcuts Cards
        JPanel shortcutsPanel = new JPanel(new GridLayout(1, 4, 14, 0));
        shortcutsPanel.setOpaque(false);
        shortcutsPanel.setMaximumSize(new Dimension(2000, 120));

        shortcutsPanel.add(createQuickActionCard("Review Requests", "Inspect risk & approve urgent classroom requests", "📋 Review Requests", () -> {
            cardLayout.show(mainContent, REQUESTS_PANEL);
            loadPendingRequests();
        }));

        shortcutsPanel.add(createQuickActionCard("AI/ML Command Hub", "No-show risk, energy forecaster & K-Means clustering", "🤖 Open AI/ML Hub", () -> {
            cardLayout.show(mainContent, AI_ML_HUB_PANEL);
            aimlHubPanel.refreshAllMLData();
        }));

        shortcutsPanel.add(createQuickActionCard("Campus Timetable", "View real-time room occupancy & booking heatmap", "📅 Open Timetable", () -> {
            cardLayout.show(mainContent, TIMETABLE_PANEL);
            timetablePanel.refreshTimetable();
        }));

        shortcutsPanel.add(createQuickActionCard("AI Demand Forecast", "Check peak traffic hours & facility forecasts", "🧠 Open AI Analytics", () -> {
            cardLayout.show(mainContent, AI_ANALYTICS_PANEL);
            aiAnalyticsPanel.refreshData();
        }));

        center.add(shortcutsPanel);

        panel.add(center, BorderLayout.CENTER);

        SwingUtilities.invokeLater(this::loadDashboardStats);

        return panel;
    }

    private JPanel createModernStatCard(String label, String value, String icon, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(8, 6));
        card.setBackground(ThemeManager.getSurface());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.getBorder(), 1, true),
                new EmptyBorder(14, 16, 14, 16)
        ));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 24));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valueLabel.setForeground(accentColor);

        JLabel textLabel = new JLabel(label);
        textLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        textLabel.setForeground(ThemeManager.getTextSecondary());

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        textPanel.add(valueLabel);
        textPanel.add(textLabel);

        card.add(iconLabel, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);
        card.putClientProperty("valueLabel", valueLabel);
        return card;
    }

    private JPanel createQuickActionCard(String title, String desc, String btnText, Runnable action) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(ThemeManager.getSurface());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.getBorder(), 1, true),
                new EmptyBorder(14, 16, 14, 16)
        ));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLbl.setForeground(ThemeManager.getTextPrimary());

        JLabel descLbl = new JLabel("<html><span style='color:#64748B; font-size:10pt;'>" + desc + "</span></html>");

        JButton btn = ThemeManager.createPrimaryButton(btnText);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.addActionListener(e -> action.run());

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(titleLbl, BorderLayout.NORTH);
        top.add(descLbl, BorderLayout.CENTER);

        card.add(top, BorderLayout.CENTER);
        card.add(btn, BorderLayout.SOUTH);
        return card;
    }

    private void loadDashboardStats() {
        if (homeStatsPanel == null) return;

        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement()) {

            int totalBookings = 0, pending = 0, approved = 0, availableResources = 0, totalUsers = 0;

            ResultSet rs1 = stmt.executeQuery("SELECT COUNT(*) FROM bookings");
            if (rs1.next()) totalBookings = rs1.getInt(1);

            ResultSet rs2 = stmt.executeQuery("SELECT COUNT(*) FROM bookings WHERE status = 'PENDING'");
            if (rs2.next()) pending = rs2.getInt(1);

            ResultSet rs3 = stmt.executeQuery("SELECT COUNT(*) FROM bookings WHERE status = 'APPROVED'");
            if (rs3.next()) approved = rs3.getInt(1);

            ResultSet rs4 = stmt.executeQuery("SELECT COUNT(*) FROM resources WHERE status = 'AVAILABLE'");
            if (rs4.next()) availableResources = rs4.getInt(1);

            ResultSet rs5 = stmt.executeQuery("SELECT COUNT(*) FROM users");
            if (rs5.next()) totalUsers = rs5.getInt(1);

            int[] values = {totalBookings, pending, approved, availableResources, totalUsers};

            for (int i = 0; i < homeStatsPanel.getComponentCount(); i++) {
                JPanel card = (JPanel) homeStatsPanel.getComponent(i);
                JLabel valueLabel = (JLabel) card.getClientProperty("valueLabel");
                if (valueLabel != null) {
                    valueLabel.setText(String.valueOf(values[i]));
                }
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load stats: " + ex.getMessage());
        }
    }

    // ===================== PENDING REQUESTS PANEL =====================
    private JPanel buildRequestsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(ThemeManager.getBackground());
        panel.setBorder(new EmptyBorder(16, 20, 16, 20));

        // Header + Live Search
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel heading = new JLabel("Pending Booking Requests & AI Risk Analysis");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 17));
        heading.setForeground(ThemeManager.getTextPrimary());

        JTextField searchField = new JTextField(16);
        searchField.putClientProperty("JTextField.placeholderText", "🔍 Live filter requests...");
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
            private void filter() {
                String q = searchField.getText().trim();
                if (q.isEmpty()) requestsSorter.setRowFilter(null);
                else requestsSorter.setRowFilter(RowFilter.regexFilter("(?i)" + q));
            }
        });

        topRow.add(heading, BorderLayout.WEST);
        topRow.add(searchField, BorderLayout.EAST);
        panel.add(topRow, BorderLayout.NORTH);

        String[] columns = {"ID", "Faculty", "Resource", "Date", "Start", "End", "Status", "AI Risk Score"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        requestsTable = new JTable(tableModel);
        ThemeManager.applyModernTableStyle(requestsTable);

        requestsSorter = new TableRowSorter<>(tableModel);
        requestsTable.setRowSorter(requestsSorter);

        requestsTable.getColumnModel().getColumn(6).setCellRenderer(new StatusPillCellRenderer());
        requestsTable.getColumnModel().getColumn(7).setCellRenderer(new StatusPillCellRenderer());
        requestsTable.getColumnModel().getColumn(7).setPreferredWidth(170);

        JScrollPane scrollPane = new JScrollPane(requestsTable);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.getBorder(), 1, true),
                new EmptyBorder(0, 0, 0, 0)
        ));
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        actionPanel.setOpaque(false);

        JButton refreshBtn = new JButton("🔄 Refresh");
        JButton inspectBtn = new JButton("🤖 Inspect AI Diagnostics");
        JButton approveBtn = new JButton("✅ Approve Selected");
        JButton rejectBtn = new JButton("❌ Reject Selected");

        approveBtn.setBackground(new Color(22, 101, 52));
        approveBtn.setForeground(Color.WHITE);
        rejectBtn.setBackground(new Color(185, 28, 28));
        rejectBtn.setForeground(Color.WHITE);

        for (JButton b : new JButton[]{refreshBtn, inspectBtn, approveBtn, rejectBtn}) {
            b.setFont(new Font("Segoe UI", Font.BOLD, 12));
            b.setFocusPainted(false);
            b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        refreshBtn.addActionListener(e -> loadPendingRequests());
        inspectBtn.addActionListener(e -> inspectRiskSelected());
        approveBtn.addActionListener(e -> confirmAndUpdateStatus("APPROVED"));
        rejectBtn.addActionListener(e -> confirmAndUpdateStatus("REJECTED"));

        actionPanel.add(refreshBtn);
        actionPanel.add(inspectBtn);
        actionPanel.add(approveBtn);
        actionPanel.add(rejectBtn);
        panel.add(actionPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void loadPendingRequests() {
        tableModel.setRowCount(0);

        try (Connection con = DBConnection.getConnection()) {
            String query = "SELECT b.booking_id, u.name AS teacher_name, r.resource_name, " +
                           "b.booking_date, b.start_time, b.end_time, b.status " +
                           "FROM bookings b " +
                           "JOIN users u ON b.teacher_id = u.id " +
                           "JOIN resources r ON b.resource_id = r.resource_id " +
                           "WHERE b.status = 'PENDING' ORDER BY b.booking_date ASC";

            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                int bookingId = rs.getInt("booking_id");
                BookingRiskDetector.RiskAssessment assessment = riskDetector.assessBooking(bookingId);

                Object[] row = {
                    bookingId,
                    rs.getString("teacher_name"),
                    rs.getString("resource_name"),
                    rs.getString("booking_date"),
                    rs.getString("start_time"),
                    rs.getString("end_time"),
                    rs.getString("status"),
                    assessment.getSummaryBadge()
                };
                tableModel.addRow(row);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    private void inspectRiskSelected() {
        int selectedRow = requestsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking from the table first!", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = requestsTable.convertRowIndexToModel(selectedRow);
        int bookingId = (int) tableModel.getValueAt(modelRow, 0);
        BookingRiskDetector.RiskAssessment a = riskDetector.assessBooking(bookingId);

        StringBuilder sb = new StringBuilder();
        sb.append("<html><body style='width: 340px; font-family: Segoe UI;'>");
        sb.append("<h3 style='color: #19376D; margin-bottom: 4px;'>🤖 AI Risk Diagnostic Report</h3>");
        sb.append("<b>Booking ID:</b> #").append(bookingId).append("<br>");
        String colStr = a.getLevel() == BookingRiskDetector.RiskLevel.LOW ? "#166534" : (a.getLevel() == BookingRiskDetector.RiskLevel.MEDIUM ? "#b45309" : "#b91c1c");
        sb.append("<b>Classification:</b> <font color='").append(colStr).append("'><b>").append(a.getLevel().getLabel()).append("</b></font><br>");
        sb.append("<b>Risk Index:</b> ").append(a.getRiskScore()).append(" / 100<br>");
        sb.append("<b>Approval Confidence:</b> ").append((int)(a.getConfidence() * 100)).append("%<br><br>");
        sb.append("<b>Diagnostic Indicators:</b><br>");
        for (String r : a.getReasons()) {
            sb.append("• ").append(r).append("<br>");
        }
        sb.append("<br><b>AI Recommendation:</b><br><i>").append(a.getRecommendation()).append("</i>");
        sb.append("</body></html>");

        JOptionPane.showMessageDialog(this, sb.toString(), "AI Risk Diagnostic: Booking #" + bookingId, JOptionPane.INFORMATION_MESSAGE);
    }

    private void confirmAndUpdateStatus(String newStatus) {
        int selectedRow = requestsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking first!");
            return;
        }

        int modelRow = requestsTable.convertRowIndexToModel(selectedRow);
        int bookingId = (int) tableModel.getValueAt(modelRow, 0);

        String action = newStatus.equals("APPROVED") ? "approve" : "reject";
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to " + action + " booking #" + bookingId + "?",
            "Confirm " + newStatus,
            JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE bookings SET status = ? WHERE booking_id = ?")) {
            ps.setString(1, newStatus);
            ps.setInt(2, bookingId);
            ps.executeUpdate();

            ThemeManager.showToast(this, "Booking #" + bookingId + " marked as " + newStatus,
                    newStatus.equals("APPROVED") ? ThemeManager.ToastType.SUCCESS : ThemeManager.ToastType.WARNING);
            loadPendingRequests();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    // ===================== ALL BOOKINGS PANEL =====================
    private JPanel buildAllBookingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(ThemeManager.getBackground());
        panel.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel heading = new JLabel("All Campus Bookings (Complete History)");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 17));
        heading.setForeground(ThemeManager.getTextPrimary());

        JTextField searchField = new JTextField(16);
        searchField.putClientProperty("JTextField.placeholderText", "🔍 Live search bookings...");
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
            private void filter() {
                String q = searchField.getText().trim();
                if (q.isEmpty()) allBookingsSorter.setRowFilter(null);
                else allBookingsSorter.setRowFilter(RowFilter.regexFilter("(?i)" + q));
            }
        });

        topRow.add(heading, BorderLayout.WEST);
        topRow.add(searchField, BorderLayout.EAST);
        panel.add(topRow, BorderLayout.NORTH);

        String[] columns = {"ID", "Faculty", "Facility", "Date", "Start", "End", "Status"};
        allBookingsModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        allBookingsTable = new JTable(allBookingsModel);
        ThemeManager.applyModernTableStyle(allBookingsTable);

        allBookingsSorter = new TableRowSorter<>(allBookingsModel);
        allBookingsTable.setRowSorter(allBookingsSorter);
        allBookingsTable.getColumnModel().getColumn(6).setCellRenderer(new StatusPillCellRenderer());

        JScrollPane scrollPane = new JScrollPane(allBookingsTable);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.getBorder(), 1, true),
                new EmptyBorder(0, 0, 0, 0)
        ));
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        bottomPanel.setOpaque(false);

        JButton refreshBtn = new JButton("🔄 Refresh");
        refreshBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        refreshBtn.addActionListener(e -> loadAllBookings());

        JButton cancelBtn = new JButton("🚫 Cancel Booking");
        cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        cancelBtn.addActionListener(e -> cancelSelectedBooking());

        bottomPanel.add(refreshBtn);
        bottomPanel.add(cancelBtn);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void cancelSelectedBooking() {
        int selectedRow = allBookingsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking to cancel.");
            return;
        }

        int modelRow = allBookingsTable.convertRowIndexToModel(selectedRow);
        int bookingId = (int) allBookingsModel.getValueAt(modelRow, 0);

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to cancel booking #" + bookingId + "?", "Confirm Cancel", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE bookings SET status = 'CANCELLED' WHERE booking_id = ?")) {
            ps.setInt(1, bookingId);
            ps.executeUpdate();
            ThemeManager.showToast(this, "Booking #" + bookingId + " has been cancelled.", ThemeManager.ToastType.INFO);
            loadAllBookings();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void loadAllBookings() {
        allBookingsModel.setRowCount(0);

        try (Connection con = DBConnection.getConnection()) {
            String query = "SELECT b.booking_id, u.name AS teacher_name, r.resource_name, " +
                           "b.booking_date, b.start_time, b.end_time, b.status " +
                           "FROM bookings b " +
                           "JOIN users u ON b.teacher_id = u.id " +
                           "JOIN resources r ON b.resource_id = r.resource_id " +
                           "ORDER BY b.booking_date DESC, b.start_time DESC";

            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("booking_id"),
                    rs.getString("teacher_name"),
                    rs.getString("resource_name"),
                    rs.getString("booking_date"),
                    rs.getString("start_time"),
                    rs.getString("end_time"),
                    rs.getString("status")
                };
                allBookingsModel.addRow(row);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    // ===================== MANAGE RESOURCES PANEL =====================
    private JPanel buildManageResourcesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(ThemeManager.getBackground());
        panel.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel heading = new JLabel("Campus Facilities & Infrastructure Management");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 17));
        heading.setForeground(ThemeManager.getTextPrimary());

        JTextField searchField = new JTextField(16);
        searchField.putClientProperty("JTextField.placeholderText", "🔍 Live search facilities...");
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
            private void filter() {
                String q = searchField.getText().trim();
                if (q.isEmpty()) resourcesSorter.setRowFilter(null);
                else resourcesSorter.setRowFilter(RowFilter.regexFilter("(?i)" + q));
            }
        });

        topRow.add(heading, BorderLayout.WEST);
        topRow.add(searchField, BorderLayout.EAST);
        panel.add(topRow, BorderLayout.NORTH);

        String[] columns = {"ID", "Facility Name", "Classification", "Student Capacity", "Operational Status"};
        resourcesModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        resourcesTable = new JTable(resourcesModel);
        ThemeManager.applyModernTableStyle(resourcesTable);

        resourcesSorter = new TableRowSorter<>(resourcesModel);
        resourcesTable.setRowSorter(resourcesSorter);

        resourcesTable.getColumnModel().getColumn(2).setCellRenderer(new StatusPillCellRenderer());
        resourcesTable.getColumnModel().getColumn(4).setCellRenderer(new StatusPillCellRenderer());

        JScrollPane scrollPane = new JScrollPane(resourcesTable);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.getBorder(), 1, true),
                new EmptyBorder(0, 0, 0, 0)
        ));
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        actionPanel.setOpaque(false);

        JButton refreshBtn = new JButton("🔄 Refresh");
        JButton toggleStatusBtn = new JButton("🔧 Toggle Available / Maintenance");
        JButton deleteBtn = new JButton("🗑️ Delete Facility");

        deleteBtn.setBackground(new Color(185, 28, 28));
        deleteBtn.setForeground(Color.WHITE);

        for (JButton b : new JButton[]{refreshBtn, toggleStatusBtn, deleteBtn}) {
            b.setFont(new Font("Segoe UI", Font.BOLD, 12));
            b.setFocusPainted(false);
            b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        refreshBtn.addActionListener(e -> loadResourcesForManagement());
        toggleStatusBtn.addActionListener(e -> toggleResourceStatus());
        deleteBtn.addActionListener(e -> deleteSelectedResource());

        actionPanel.add(refreshBtn);
        actionPanel.add(toggleStatusBtn);
        actionPanel.add(deleteBtn);
        panel.add(actionPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void loadResourcesForManagement() {
        resourcesModel.setRowCount(0);

        try (Connection con = DBConnection.getConnection()) {
            String query = "SELECT resource_id, resource_name, resource_type, capacity, status FROM resources ORDER BY resource_name";
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("resource_id"),
                    rs.getString("resource_name"),
                    rs.getString("resource_type"),
                    rs.getInt("capacity"),
                    rs.getString("status")
                };
                resourcesModel.addRow(row);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    private void toggleResourceStatus() {
        int selectedRow = resourcesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a resource first!");
            return;
        }

        int modelRow = resourcesTable.convertRowIndexToModel(selectedRow);
        int resourceId = (int) resourcesModel.getValueAt(modelRow, 0);
        String currentStatus = (String) resourcesModel.getValueAt(modelRow, 4);
        String newStatus = currentStatus.equals("AVAILABLE") ? "MAINTENANCE" : "AVAILABLE";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE resources SET status = ? WHERE resource_id = ?")) {
            ps.setString(1, newStatus);
            ps.setInt(2, resourceId);
            ps.executeUpdate();

            ThemeManager.showToast(this, "Resource status updated to " + newStatus, ThemeManager.ToastType.SUCCESS);
            loadResourcesForManagement();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    private void deleteSelectedResource() {
        int selectedRow = resourcesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a resource first!");
            return;
        }

        int modelRow = resourcesTable.convertRowIndexToModel(selectedRow);
        int resourceId = (int) resourcesModel.getValueAt(modelRow, 0);
        String resourceName = (String) resourcesModel.getValueAt(modelRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete \"" + resourceName + "\"?\nThis action cannot be undone.",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection con = DBConnection.getConnection()) {
            String checkQuery = "SELECT COUNT(*) FROM bookings WHERE resource_id = ?";
            PreparedStatement checkPs = con.prepareStatement(checkQuery);
            checkPs.setInt(1, resourceId);
            ResultSet checkRs = checkPs.executeQuery();
            checkRs.next();

            if (checkRs.getInt(1) > 0) {
                JOptionPane.showMessageDialog(this,
                    "Cannot delete this resource — it has existing booking history.\n" +
                    "Set it to 'MAINTENANCE' instead.", "Dependency Conflict", JOptionPane.WARNING_MESSAGE);
                return;
            }

            PreparedStatement deletePs = con.prepareStatement("DELETE FROM resources WHERE resource_id = ?");
            deletePs.setInt(1, resourceId);
            deletePs.executeUpdate();

            ThemeManager.showToast(this, "\"" + resourceName + "\" deleted successfully.", ThemeManager.ToastType.INFO);
            loadResourcesForManagement();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    private void exportReportToCSV() {
        try (Connection con = DBConnection.getConnection()) {
            String query = "SELECT b.booking_id, u.name AS teacher_name, r.resource_name, " +
                           "b.booking_date, b.start_time, b.end_time, b.status " +
                           "FROM bookings b " +
                           "JOIN users u ON b.teacher_id = u.id " +
                           "JOIN resources r ON b.resource_id = r.resource_id " +
                           "ORDER BY b.booking_date DESC";

            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            FileWriter writer = new FileWriter("booking_report.csv");
            writer.write("Booking ID,Faculty,Resource,Date,Start Time,End Time,Status\n");

            int count = 0;
            while (rs.next()) {
                writer.write(rs.getInt("booking_id") + ",\"" +
                            rs.getString("teacher_name") + "\",\"" +
                            rs.getString("resource_name") + "\"," +
                            rs.getString("booking_date") + "," +
                            rs.getString("start_time") + "," +
                            rs.getString("end_time") + "," +
                            rs.getString("status") + "\n");
                count++;
            }
            writer.close();

            ThemeManager.showToast(this, "Exported " + count + " bookings to booking_report.csv", ThemeManager.ToastType.SUCCESS);
            JOptionPane.showMessageDialog(this,
                "✅ " + count + " bookings exported successfully to 'booking_report.csv' in project directory.",
                "Export Complete", JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException | IOException ex) {
            JOptionPane.showMessageDialog(this, "Export Error: " + ex.getMessage());
        }
    }
}