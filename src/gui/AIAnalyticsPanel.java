package gui;

import ai.DemandForecaster;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class AIAnalyticsPanel extends JPanel {

    private DemandForecaster forecaster = new DemandForecaster();
    private DemandForecaster.ForecastData forecastData;

    private JPanel cardsPanel;
    private JPanel chartWrapperPanel;
    private JPanel insightsPanel;

    public AIAnalyticsPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(ThemeManager.getBackground());
        setBorder(new EmptyBorder(18, 20, 18, 20));

        add(buildHeader(), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(ThemeManager.getBackground());

        cardsPanel = new JPanel(new GridLayout(1, 4, 12, 0));
        cardsPanel.setBackground(ThemeManager.getBackground());
        cardsPanel.setMaximumSize(new Dimension(2000, 95));

        chartWrapperPanel = new JPanel(new BorderLayout(10, 10));
        chartWrapperPanel.setBackground(ThemeManager.getSurface());
        chartWrapperPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.getBorder(), 1, true),
                new EmptyBorder(14, 18, 14, 18)
        ));

        insightsPanel = new JPanel();
        insightsPanel.setLayout(new BoxLayout(insightsPanel, BoxLayout.Y_AXIS));
        insightsPanel.setBackground(ThemeManager.getSurface());
        insightsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.getBorder(), 1, true),
                new EmptyBorder(14, 18, 14, 18)
        ));

        centerPanel.add(cardsPanel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 14)));
        centerPanel.add(chartWrapperPanel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 14)));
        centerPanel.add(insightsPanel);

        JScrollPane scroll = new JScrollPane(centerPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        add(scroll, BorderLayout.CENTER);

        refreshData();

        ThemeManager.addThemeChangeListener(isDark -> {
            setBackground(ThemeManager.getBackground());
            centerPanel.setBackground(ThemeManager.getBackground());
            cardsPanel.setBackground(ThemeManager.getBackground());
            chartWrapperPanel.setBackground(ThemeManager.getSurface());
            chartWrapperPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ThemeManager.getBorder(), 1, true),
                    new EmptyBorder(14, 18, 14, 18)
            ));
            insightsPanel.setBackground(ThemeManager.getSurface());
            insightsPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ThemeManager.getBorder(), 1, true),
                    new EmptyBorder(14, 18, 14, 18)
            ));
            refreshData();
        });
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("🧠 AI Campus Demand & Infrastructure Forecaster");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(ThemeManager.getTextPrimary());

        JButton refreshBtn = ThemeManager.createPrimaryButton("⚡ Re-run ML Model");
        refreshBtn.addActionListener(e -> refreshData());

        header.add(title, BorderLayout.WEST);
        header.add(refreshBtn, BorderLayout.EAST);
        return header;
    }

    public void refreshData() {
        forecastData = forecaster.computeForecast();

        // 1. Refresh metric cards
        cardsPanel.removeAll();
        cardsPanel.add(createMetricCard("🔥 Peak Load Hour", String.format("%02d:00 (%.0f%%)", forecastData.peakHour, forecastData.peakPercentage), new Color(220, 53, 69)));
        cardsPanel.add(createMetricCard("📅 Busiest Day", forecastData.busiestDay, new Color(245, 158, 11)));
        cardsPanel.add(createMetricCard("🛠️ Maintenance Window", String.format("%02d:00 (%.0f%%)", forecastData.lowestHour, forecastData.lowestPercentage), new Color(22, 101, 52)));
        cardsPanel.add(createMetricCard("🏢 Top Asset Class", forecastData.mostDemandedType, new Color(59, 130, 246)));
        cardsPanel.revalidate();
        cardsPanel.repaint();

        // 2. Refresh chart
        chartWrapperPanel.removeAll();
        JLabel chartTitle = new JLabel("Predicted Hourly Campus Load (8:00 AM - 6:00 PM)");
        chartTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        chartTitle.setForeground(ThemeManager.getTextPrimary());
        chartWrapperPanel.add(chartTitle, BorderLayout.NORTH);
        chartWrapperPanel.add(new DemandChart(forecastData), BorderLayout.CENTER);
        chartWrapperPanel.revalidate();
        chartWrapperPanel.repaint();

        // 3. Refresh Insights
        insightsPanel.removeAll();
        JLabel insightTitle = new JLabel("💡 Actionable AI Recommendations for Campus Operations");
        insightTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        insightTitle.setForeground(ThemeManager.getTextPrimary());
        insightsPanel.add(insightTitle);
        insightsPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        for (String insight : forecastData.aiInsights) {
            JLabel lbl = new JLabel("•  " + insight);
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lbl.setForeground(ThemeManager.getTextSecondary());
            insightsPanel.add(lbl);
            insightsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        }
        insightsPanel.revalidate();
        insightsPanel.repaint();
    }

    private JPanel createMetricCard(String title, String value, Color accent) {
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

        JLabel valLbl = new JLabel(value);
        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        valLbl.setForeground(accent);

        card.add(titleLbl);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(valLbl);
        return card;
    }

    private static class DemandChart extends JPanel {
        private DemandForecaster.ForecastData data;

        public DemandChart(DemandForecaster.ForecastData data) {
            this.data = data;
            setPreferredSize(new Dimension(650, 190));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (data == null) return;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            int paddingLeft = 40;
            int paddingBottom = 30;
            int paddingTop = 25;
            int chartHeight = height - paddingTop - paddingBottom;
            int chartWidth = width - paddingLeft - 20;

            // Draw baseline grid lines
            g2.setColor(ThemeManager.getBorder());
            g2.drawLine(paddingLeft, paddingTop, paddingLeft + chartWidth, paddingTop);
            g2.drawLine(paddingLeft, paddingTop + chartHeight / 2, paddingLeft + chartWidth, paddingTop + chartHeight / 2);
            g2.drawLine(paddingLeft, paddingTop + chartHeight, paddingLeft + chartWidth, paddingTop + chartHeight);

            g2.setColor(ThemeManager.getTextSecondary());
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.drawString("100%", 5, paddingTop + 4);
            g2.drawString("50%", 10, paddingTop + chartHeight / 2 + 4);
            g2.drawString("0%", 15, paddingTop + chartHeight + 4);

            int numBars = data.hours.length;
            int barGap = 12;
            int totalBarWidth = (chartWidth - (numBars * barGap)) / numBars;
            int barWidth = Math.max(16, Math.min(38, totalBarWidth));

            for (int i = 0; i < numBars; i++) {
                int x = paddingLeft + 10 + i * (barWidth + barGap);
                double util = data.hourlyUtilization[i];
                int barH = (int) ((util / 100.0) * chartHeight);
                int y = paddingTop + chartHeight - barH;

                Color topColor;
                Color bottomColor;
                if (util >= 75) {
                    topColor = new Color(239, 68, 68);
                    bottomColor = new Color(245, 158, 11);
                } else if (util >= 45) {
                    topColor = new Color(59, 130, 246);
                    bottomColor = new Color(147, 197, 253);
                } else {
                    topColor = new Color(16, 185, 129);
                    bottomColor = new Color(110, 231, 183);
                }

                GradientPaint gp = new GradientPaint(x, y, topColor, x, paddingTop + chartHeight, bottomColor);
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Double(x, y, barWidth, barH, 8, 8));

                // Value label on top
                g2.setColor(ThemeManager.getTextPrimary());
                g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                String valStr = String.format("%.0f%%", util);
                int strW = g2.getFontMetrics().stringWidth(valStr);
                g2.drawString(valStr, x + (barWidth - strW) / 2, y - 4);

                // Hour label below
                g2.setColor(ThemeManager.getTextSecondary());
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                String hrStr = data.hours[i] + ":00";
                int hrW = g2.getFontMetrics().stringWidth(hrStr);
                g2.drawString(hrStr, x + (barWidth - hrW) / 2, paddingTop + chartHeight + 16);
            }

            g2.dispose();
        }
    }
}
