package gui;

import ai.EcoEnergyForecaster;
import ai.FacilityClusterer;
import ai.NoShowPredictor;
import service.DBConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.DayOfWeek;
import java.util.List;

/**
 * AIMLHubPanel:
 * Comprehensive Machine Learning & AI Command Center.
 * Houses:
 * 1. Supervised No-Show Risk Classifier
 * 2. Multivariate Eco-Energy & Carbon Forecaster
 * 3. Unsupervised K-Means Facility Clustering (k=3)
 * 4. Interactive Real-time ML Prediction Simulator / Sandbox
 */
public class AIMLHubPanel extends JPanel {

    private JTabbedPane tabbedPane;
    private NoShowPredictor noShowPredictor = new NoShowPredictor();
    private EcoEnergyForecaster energyForecaster = new EcoEnergyForecaster();
    private FacilityClusterer facilityClusterer = new FacilityClusterer();

    // No-Show Table
    private DefaultTableModel noShowModel;
    private JTable noShowTable;

    // Energy KPI Labels
    private JLabel totalKWhLabel, costLabel, co2Label, savingsLabel;
    private JPanel greenTipsPanel;

    // Cluster Container
    private JPanel clusterCardsPanel;

    // Simulator components
    private JSlider leadTimeSlider;
    private JSlider attendeesSlider;
    private JSlider durationSlider;
    private JComboBox<String> hourCombo;
    private JComboBox<String> dayCombo;
    private JSlider cancelRateSlider;
    private JLabel simProbLabel, simEnergyLabel, simCO2Label, simActionLabel;
    private JProgressBar simRiskBar;

    public AIMLHubPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(ThemeManager.getBackground());
        setBorder(new EmptyBorder(16, 20, 16, 20));

        add(buildHeader(), BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));

        tabbedPane.addTab("🎯 No-Show Risk Classifier", buildNoShowPanel());
        tabbedPane.addTab("🌱 Eco-Energy & Carbon Forecaster", buildEnergyPanel());
        tabbedPane.addTab("🔬 K-Means Facility Clusters", buildClusteringPanel());
        tabbedPane.addTab("🎛️ Interactive ML Simulator", buildSimulatorPanel());

        add(tabbedPane, BorderLayout.CENTER);

        refreshAllMLData();

        ThemeManager.addThemeChangeListener(isDark -> {
            setBackground(ThemeManager.getBackground());
            repaint();
        });
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("🤖 Campus AI & Machine Learning Intelligence Hub");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(ThemeManager.getTextPrimary());

        JButton refreshBtn = ThemeManager.createPrimaryButton("⚡ Retrain & Refresh ML Models");
        refreshBtn.addActionListener(e -> refreshAllMLData());

        header.add(title, BorderLayout.WEST);
        header.add(refreshBtn, BorderLayout.EAST);
        return header;
    }

    // ==========================================
    // 1. NO-SHOW CLASSIFIER PANEL
    // ==========================================
    private JPanel buildNoShowPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(ThemeManager.getSurface());
        panel.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel desc = new JLabel("<html><span style='font-size:11pt; font-weight:bold;'>Supervised Logistic Classifier: Attendance & Cancellation Propensity</span><br>" +
                "<span style='color:#64748B;'>Predicts the probability of reservation no-shows using lead time, faculty historical reliability, and slot attrition.</span></html>");
        panel.add(desc, BorderLayout.NORTH);

        String[] cols = {"Booking ID", "Faculty", "Resource", "Date", "Slot", "ML No-Show Risk", "Classification Tier"};
        noShowModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        noShowTable = new JTable(noShowModel);
        ThemeManager.applyModernTableStyle(noShowTable);
        noShowTable.getColumnModel().getColumn(5).setCellRenderer(new StatusPillCellRenderer());
        noShowTable.getColumnModel().getColumn(6).setCellRenderer(new StatusPillCellRenderer());

        JScrollPane scroll = new JScrollPane(noShowTable);
        panel.add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        bottom.setOpaque(false);

        JButton inspectBtn = ThemeManager.createPrimaryButton("🔍 Inspect Feature Attributions");
        inspectBtn.addActionListener(e -> inspectNoShowSelected());
        bottom.add(inspectBtn);

        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void inspectNoShowSelected() {
        int sel = noShowTable.getSelectedRow();
        if (sel == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking from the table first!");
            return;
        }
        int bId = (int) noShowModel.getValueAt(sel, 0);
        NoShowPredictor.PredictionResult res = noShowPredictor.predictBooking(bId);

        StringBuilder sb = new StringBuilder();
        sb.append("<html><body style='width:340px; font-family:Segoe UI;'>");
        sb.append("<h3 style='color:#1E3A8A; margin-bottom:4px;'>🎯 ML No-Show Risk Diagnostic</h3>");
        sb.append("<b>Booking ID:</b> #").append(bId).append("<br>");
        sb.append("<b>Predicted No-Show Probability:</b> ").append(res.getNoShowProbability()).append("%<br>");
        sb.append("<b>Risk Tier:</b> ").append(res.getRiskTier()).append("<br><br>");
        sb.append("<b>Primary ML Feature Attributions:</b><br>");
        for (String f : res.getPrimaryFactors()) {
            sb.append("• ").append(f).append("<br>");
        }
        sb.append("<br><b>Recommended Mitigation:</b><br><i>").append(res.getRecommendedAction()).append("</i>");
        sb.append("</body></html>");

        JOptionPane.showMessageDialog(this, sb.toString(), "Diagnostic: Booking #" + bId, JOptionPane.INFORMATION_MESSAGE);
    }

    // ==========================================
    // 2. ECO-ENERGY & CARBON PANEL
    // ==========================================
    private JPanel buildEnergyPanel() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBackground(ThemeManager.getSurface());
        panel.setBorder(new EmptyBorder(16, 18, 16, 18));

        // KPI Cards Row
        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiRow.setOpaque(false);
        kpiRow.setMaximumSize(new Dimension(2000, 95));

        totalKWhLabel = new JLabel("0 kWh");
        costLabel = new JLabel("₹0");
        co2Label = new JLabel("0 kg");
        savingsLabel = new JLabel("0 kWh");

        kpiRow.add(createKpiCard("⚡ Predicted Power Load", totalKWhLabel, new Color(37, 99, 235)));
        kpiRow.add(createKpiCard("💰 Est. Electricity Cost", costLabel, new Color(217, 119, 6)));
        kpiRow.add(createKpiCard("🌱 Carbon Footprint", co2Label, new Color(220, 38, 38)));
        kpiRow.add(createKpiCard("♻️ Potential Eco-Savings", savingsLabel, new Color(22, 101, 52)));

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);

        center.add(kpiRow);
        center.add(Box.createRigidArea(new Dimension(0, 16)));

        // Sustainability recommendations box
        greenTipsPanel = new JPanel();
        greenTipsPanel.setLayout(new BoxLayout(greenTipsPanel, BoxLayout.Y_AXIS));
        greenTipsPanel.setBackground(new Color(240, 253, 244));
        greenTipsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(187, 247, 208), 1, true),
                new EmptyBorder(14, 16, 14, 16)
        ));

        center.add(greenTipsPanel);
        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(ThemeManager.getSurface());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.getBorder(), 1, true),
                new EmptyBorder(12, 14, 12, 14)
        ));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        titleLbl.setForeground(ThemeManager.getTextSecondary());

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(accent);

        card.add(titleLbl);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(valueLabel);
        return card;
    }

    // ==========================================
    // 3. K-MEANS CLUSTERING PANEL
    // ==========================================
    private JPanel buildClusteringPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(ThemeManager.getSurface());
        panel.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel info = new JLabel("<html><span style='font-size:11pt; font-weight:bold;'>Unsupervised K-Means Facility Clusters (k=3)</span><br>" +
                "<span style='color:#64748B;'>Clusters 34 campus facilities based on student capacity density, booking velocity, and average reservation duration.</span></html>");
        panel.add(info, BorderLayout.NORTH);

        clusterCardsPanel = new JPanel(new GridLayout(1, 3, 14, 0));
        clusterCardsPanel.setOpaque(false);

        panel.add(new JScrollPane(clusterCardsPanel), BorderLayout.CENTER);
        return panel;
    }

    // ==========================================
    // 4. INTERACTIVE ML SIMULATOR / SANDBOX
    // ==========================================
    private JPanel buildSimulatorPanel() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBackground(ThemeManager.getSurface());
        panel.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel title = new JLabel("<html><span style='font-size:12pt; font-weight:bold;'>🎛️ Interactive Real-Time Machine Learning Sandbox</span><br>" +
                "<span style='color:#64748B;'>Adjust feature parameters to observe real-time classification probability and multivariate regression calculations.</span></html>");
        panel.add(title, BorderLayout.NORTH);

        JPanel formAndOutputs = new JPanel(new GridLayout(1, 2, 20, 0));
        formAndOutputs.setOpaque(false);

        // Inputs Column
        JPanel inputs = new JPanel();
        inputs.setLayout(new BoxLayout(inputs, BoxLayout.Y_AXIS));
        inputs.setOpaque(false);

        // Lead Time Slider
        JLabel leadLbl = new JLabel("Lead Time (Advance Days): 7 days");
        leadTimeSlider = new JSlider(0, 30, 7);
        leadTimeSlider.addChangeListener(e -> {
            leadLbl.setText("Lead Time (Advance Days): " + leadTimeSlider.getValue() + " days");
            runSimulation();
        });

        // Attendees Slider
        JLabel attLbl = new JLabel("Expected Attendees: 40 students");
        attendeesSlider = new JSlider(10, 250, 40);
        attendeesSlider.addChangeListener(e -> {
            attLbl.setText("Expected Attendees: " + attendeesSlider.getValue() + " students");
            runSimulation();
        });

        // Duration Slider
        JLabel durLbl = new JLabel("Reservation Duration: 2.0 hours");
        durationSlider = new JSlider(1, 6, 2);
        durationSlider.addChangeListener(e -> {
            durLbl.setText("Reservation Duration: " + durationSlider.getValue() + ".0 hours");
            runSimulation();
        });

        // Start Hour Dropdown
        JLabel hrLbl = new JLabel("Scheduled Start Hour:");
        hourCombo = new JComboBox<>(new String[]{"08:00 AM (Early Window)", "10:00 AM (Mid Morning)", "01:00 PM (Afternoon)", "05:00 PM (Late Window)"});
        hourCombo.setSelectedIndex(1);
        hourCombo.addActionListener(e -> runSimulation());

        // Day Dropdown
        JLabel dayLbl = new JLabel("Scheduled Day of Week:");
        dayCombo = new JComboBox<>(new String[]{"Monday", "Wednesday", "Friday (High Attrition)", "Saturday"});
        dayCombo.setSelectedIndex(0);
        dayCombo.addActionListener(e -> runSimulation());

        // Historical Faculty Cancellation Propensity
        JLabel cancelLbl = new JLabel("Faculty Cancellation Propensity: 10%");
        cancelRateSlider = new JSlider(0, 50, 10);
        cancelRateSlider.addChangeListener(e -> {
            cancelLbl.setText("Faculty Cancellation Propensity: " + cancelRateSlider.getValue() + "%");
            runSimulation();
        });

        inputs.add(leadLbl);
        inputs.add(leadTimeSlider);
        inputs.add(Box.createRigidArea(new Dimension(0, 10)));
        inputs.add(attLbl);
        inputs.add(attendeesSlider);
        inputs.add(Box.createRigidArea(new Dimension(0, 10)));
        inputs.add(durLbl);
        inputs.add(durationSlider);
        inputs.add(Box.createRigidArea(new Dimension(0, 10)));
        inputs.add(hrLbl);
        inputs.add(hourCombo);
        inputs.add(Box.createRigidArea(new Dimension(0, 10)));
        inputs.add(dayLbl);
        inputs.add(dayCombo);
        inputs.add(Box.createRigidArea(new Dimension(0, 10)));
        inputs.add(cancelLbl);
        inputs.add(cancelRateSlider);

        // Outputs Column
        JPanel outputs = new JPanel();
        outputs.setLayout(new BoxLayout(outputs, BoxLayout.Y_AXIS));
        outputs.setBackground(new Color(248, 250, 252));
        outputs.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
                new EmptyBorder(16, 18, 16, 18)
        ));

        JLabel outTitle = new JLabel("🎯 Real-Time ML Model Outputs");
        outTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        outTitle.setForeground(ThemeManager.getPrimary());

        simProbLabel = new JLabel("Predicted No-Show Risk: 18.2%");
        simProbLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));

        simRiskBar = new JProgressBar(0, 100);
        simRiskBar.setValue(18);
        simRiskBar.setForeground(new Color(34, 197, 94));
        simRiskBar.setPreferredSize(new Dimension(250, 14));

        simEnergyLabel = new JLabel("Predicted Power Consumption: 15.4 kWh");
        simEnergyLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        simCO2Label = new JLabel("Predicted Carbon Emissions: 12.6 kg CO2");
        simCO2Label.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        simActionLabel = new JLabel("<html><b>AI Action:</b> Low attrition risk. Safe for confirmed allocation.</html>");
        simActionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        simActionLabel.setForeground(new Color(22, 101, 52));

        outputs.add(outTitle);
        outputs.add(Box.createRigidArea(new Dimension(0, 14)));
        outputs.add(simProbLabel);
        outputs.add(Box.createRigidArea(new Dimension(0, 6)));
        outputs.add(simRiskBar);
        outputs.add(Box.createRigidArea(new Dimension(0, 16)));
        outputs.add(simEnergyLabel);
        outputs.add(Box.createRigidArea(new Dimension(0, 8)));
        outputs.add(simCO2Label);
        outputs.add(Box.createRigidArea(new Dimension(0, 16)));
        outputs.add(simActionLabel);

        formAndOutputs.add(inputs);
        formAndOutputs.add(outputs);

        panel.add(formAndOutputs, BorderLayout.CENTER);

        runSimulation();
        return panel;
    }

    private void runSimulation() {
        if (simProbLabel == null) return;

        int lead = leadTimeSlider.getValue();
        int attendees = attendeesSlider.getValue();
        double dur = durationSlider.getValue();
        double cancelProp = cancelRateSlider.getValue() / 100.0;

        int hr = 10;
        String hrStr = (String) hourCombo.getSelectedItem();
        if (hrStr != null) {
            if (hrStr.contains("08:00")) hr = 8;
            else if (hrStr.contains("01:00")) hr = 13;
            else if (hrStr.contains("05:00")) hr = 17;
        }

        DayOfWeek dow = DayOfWeek.MONDAY;
        String dayStr = (String) dayCombo.getSelectedItem();
        if (dayStr != null) {
            if (dayStr.contains("Friday")) dow = DayOfWeek.FRIDAY;
            else if (dayStr.contains("Saturday")) dow = DayOfWeek.SATURDAY;
        }

        // Run No-Show Classifier
        NoShowPredictor.PredictionResult pRes = noShowPredictor.simulate(lead, dur, hr, dow, cancelProp);
        simProbLabel.setText(String.format("Predicted No-Show Risk: %.1f%% (%s)", pRes.getNoShowProbability(), pRes.getRiskTier()));
        simRiskBar.setValue((int) pRes.getNoShowProbability());

        if (pRes.getNoShowProbability() >= 50.0) {
            simRiskBar.setForeground(new Color(239, 68, 68));
            simProbLabel.setForeground(new Color(185, 28, 28));
        } else if (pRes.getNoShowProbability() >= 25.0) {
            simRiskBar.setForeground(new Color(245, 158, 11));
            simProbLabel.setForeground(new Color(180, 83, 9));
        } else {
            simRiskBar.setForeground(new Color(34, 197, 94));
            simProbLabel.setForeground(new Color(22, 101, 52));
        }

        simActionLabel.setText("<html><b>AI Action:</b> " + pRes.getRecommendedAction() + "</html>");

        // Run Energy Forecaster
        EcoEnergyForecaster.SingleBookingEnergy eRes = energyForecaster.calculateBookingEnergy(
                attendees > 100 ? "Seminar Hall" : (attendees > 50 ? "Classroom" : "Lab"), attendees, dur);
        simEnergyLabel.setText(String.format("Predicted Power Consumption: %.1f kWh (Est. ₹%.0f)", eRes.predictedKWh, eRes.predictedKWh * 8.5));
        simCO2Label.setText(String.format("Predicted Carbon Emissions: %.1f kg CO₂", eRes.predictedKgCO2));
    }

    public void refreshAllMLData() {
        // 1. Refresh No-Show Table
        noShowModel.setRowCount(0);
        try (Connection con = DBConnection.getConnection()) {
            String q = "SELECT b.booking_id, u.name AS teacher_name, r.resource_name, " +
                       "b.booking_date, b.start_time, b.end_time, b.status " +
                       "FROM bookings b " +
                       "JOIN users u ON b.teacher_id = u.id " +
                       "JOIN resources r ON b.resource_id = r.resource_id " +
                       "WHERE b.status IN ('PENDING', 'APPROVED') " +
                       "ORDER BY b.booking_date ASC LIMIT 25";

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(q);
            while (rs.next()) {
                int bId = rs.getInt("booking_id");
                NoShowPredictor.PredictionResult p = noShowPredictor.predictBooking(bId);

                noShowModel.addRow(new Object[]{
                    bId,
                    rs.getString("teacher_name"),
                    rs.getString("resource_name"),
                    rs.getString("booking_date"),
                    rs.getString("start_time").substring(0, 5) + " - " + rs.getString("end_time").substring(0, 5),
                    p.getBadgeText(),
                    p.getRiskTier()
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        // 2. Refresh Energy Metrics
        EcoEnergyForecaster.EnergyMetrics em = energyForecaster.computeCampusDailyEnergy(null);
        totalKWhLabel.setText(em.totalKWh + " kWh");
        costLabel.setText("₹" + (int) em.estimatedCostINR);
        co2Label.setText(em.totalKgCO2 + " kg CO₂");
        savingsLabel.setText(em.savedKWhByOptimization + " kWh");

        greenTipsPanel.removeAll();
        JLabel tipsHeading = new JLabel("🌱 AI Green Campus Sustainability Recommendations");
        tipsHeading.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tipsHeading.setForeground(new Color(22, 101, 52));
        greenTipsPanel.add(tipsHeading);
        greenTipsPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        for (String tip : em.greenInsights) {
            JLabel tipLbl = new JLabel("• " + tip);
            tipLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            tipLbl.setForeground(new Color(30, 41, 59));
            greenTipsPanel.add(tipLbl);
            greenTipsPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        }
        greenTipsPanel.revalidate();
        greenTipsPanel.repaint();

        // 3. Refresh K-Means Clusters
        clusterCardsPanel.removeAll();
        List<FacilityClusterer.ClusterSummary> clusters = facilityClusterer.runClustering();
        for (FacilityClusterer.ClusterSummary c : clusters) {
            clusterCardsPanel.add(createClusterCard(c));
        }
        clusterCardsPanel.revalidate();
        clusterCardsPanel.repaint();
    }

    private JPanel createClusterCard(FacilityClusterer.ClusterSummary c) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(ThemeManager.getSurface());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.getBorder(), 1, true),
                new EmptyBorder(14, 16, 14, 16)
        ));

        JLabel title = new JLabel(c.name);
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));
        title.setForeground(Color.decode(c.colorHex));

        JLabel desc = new JLabel("<html><span style='color:#64748B; font-size:10pt;'>" + c.description + "</span></html>");

        JLabel stats = new JLabel(String.format("<html><b>Centroid:</b> %d seats | %.1f avg bookings</html>",
                (int) c.centroidCapacity, c.centroidBookings));
        stats.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        DefaultListModel<String> listModel = new DefaultListModel<>();
        for (String m : c.memberNames) {
            listModel.addElement(m);
        }
        JList<String> list = new JList<>(listModel);
        list.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        list.setVisibleRowCount(6);
        JScrollPane listScroll = new JScrollPane(list);
        listScroll.setPreferredSize(new Dimension(180, 110));

        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(desc);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(stats);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(listScroll);
        return card;
    }
}
