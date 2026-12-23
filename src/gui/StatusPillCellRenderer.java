package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * StatusPillCellRenderer:
 * Renders table status, risk levels, and resource types as clean, modern rounded pill badges.
 */
public class StatusPillCellRenderer extends DefaultTableCellRenderer {

    private String text = "";
    private Color bg = Color.LIGHT_GRAY;
    private Color fg = Color.BLACK;

    public StatusPillCellRenderer() {
        setHorizontalAlignment(SwingConstants.CENTER);
        setOpaque(false);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus,
                                                   int row, int column) {
        text = value != null ? value.toString() : "";
        String upper = text.toUpperCase();

        if (upper.contains("APPROVED") || upper.contains("LOW RISK") || upper.contains("AVAILABLE")) {
            bg = ThemeManager.STATUS_APPROVED_BG;
            fg = ThemeManager.STATUS_APPROVED_FG;
        } else if (upper.contains("PENDING") || upper.contains("MEDIUM RISK")) {
            bg = ThemeManager.STATUS_PENDING_BG;
            fg = ThemeManager.STATUS_PENDING_FG;
        } else if (upper.contains("REJECTED") || upper.contains("HIGH RISK") || upper.contains("MAINTENANCE") || upper.contains("BOOKED")) {
            bg = ThemeManager.STATUS_REJECTED_BG;
            fg = ThemeManager.STATUS_REJECTED_FG;
        } else if (upper.contains("CANCELLED")) {
            bg = ThemeManager.STATUS_CANCELLED_BG;
            fg = ThemeManager.STATUS_CANCELLED_FG;
        } else if (upper.contains("LAB")) {
            bg = new Color(224, 231, 255);
            fg = new Color(67, 56, 202);
        } else if (upper.contains("SEMINAR")) {
            bg = new Color(243, 232, 255);
            fg = new Color(126, 34, 206);
        } else if (upper.contains("CLASSROOM")) {
            bg = new Color(204, 251, 241);
            fg = new Color(15, 118, 110);
        } else {
            bg = new Color(241, 245, 249);
            fg = new Color(51, 65, 85);
        }

        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int height = 24;
        int y = (getHeight() - height) / 2;

        Font font = new Font("Segoe UI", Font.BOLD, 11);
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();
        int textWidth = fm.stringWidth(text);
        int pillWidth = Math.max(textWidth + 20, 80);
        int x = (getWidth() - pillWidth) / 2;

        // Pill background
        g2.setColor(bg);
        g2.fill(new RoundRectangle2D.Float(x, y, pillWidth, height, 16, 16));

        // Pill border
        g2.setColor(new Color(fg.getRed(), fg.getGreen(), fg.getBlue(), 60));
        g2.draw(new RoundRectangle2D.Float(x, y, pillWidth, height, 16, 16));

        // Text
        g2.setColor(fg);
        int textX = x + (pillWidth - textWidth) / 2;
        int textY = y + ((height - fm.getHeight()) / 2) + fm.getAscent();
        g2.drawString(text, textX, textY);

        g2.dispose();
    }
}
