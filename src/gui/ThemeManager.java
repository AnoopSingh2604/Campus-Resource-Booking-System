package gui;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ThemeManager:
 * Provides central theme control (Dark & Light modes), cohesive modern typography,
 * consistent campus color tokens, and utility methods for styling tables, cards,
 * and toast notifications.
 */
public class ThemeManager {

    public interface ThemeChangeListener {
        void onThemeChanged(boolean isDark);
    }

    private static boolean isDark = false;
    private static final List<ThemeChangeListener> listeners = new ArrayList<>();

    // Light Theme Colors
    public static final Color LIGHT_PRIMARY = new Color(25, 55, 109);
    public static final Color LIGHT_ACCENT = new Color(240, 180, 41);
    public static final Color LIGHT_BG = new Color(245, 247, 250);
    public static final Color LIGHT_SURFACE = Color.WHITE;
    public static final Color LIGHT_BORDER = new Color(226, 232, 240);
    public static final Color LIGHT_TEXT_PRIMARY = new Color(15, 23, 42);
    public static final Color LIGHT_TEXT_SECONDARY = new Color(100, 116, 139);

    // Dark Theme Colors
    public static final Color DARK_PRIMARY = new Color(59, 130, 246);
    public static final Color DARK_ACCENT = new Color(251, 191, 36);
    public static final Color DARK_BG = new Color(15, 23, 42);
    public static final Color DARK_SURFACE = new Color(30, 41, 59);
    public static final Color DARK_BORDER = new Color(51, 65, 85);
    public static final Color DARK_TEXT_PRIMARY = new Color(248, 250, 252);
    public static final Color DARK_TEXT_SECONDARY = new Color(148, 163, 184);

    // Universal Status Colors
    public static final Color STATUS_APPROVED_BG = new Color(220, 252, 231);
    public static final Color STATUS_APPROVED_FG = new Color(22, 101, 52);

    public static final Color STATUS_PENDING_BG = new Color(254, 243, 199);
    public static final Color STATUS_PENDING_FG = new Color(180, 83, 9);

    public static final Color STATUS_REJECTED_BG = new Color(254, 226, 226);
    public static final Color STATUS_REJECTED_FG = new Color(185, 28, 28);

    public static final Color STATUS_CANCELLED_BG = new Color(241, 245, 249);
    public static final Color STATUS_CANCELLED_FG = new Color(71, 85, 105);

    static {
        setupGlobalFlatLafDefaults();
    }

    public static void initializeTheme() {
        try {
            setupGlobalFlatLafDefaults();
            UIManager.setLookAndFeel(new FlatLightLaf());
            isDark = false;
        } catch (Exception e) {
            System.err.println("Could not initialize FlatLaf: " + e.getMessage());
        }
    }

    private static void setupGlobalFlatLafDefaults() {
        UIManager.put("Button.arc", 12);
        UIManager.put("Component.arc", 10);
        UIManager.put("ProgressBar.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("ScrollBar.showButtons", false);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("Table.rowHeight", 38);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 1));
        UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 13));
    }

    public static boolean isDarkMode() {
        return isDark;
    }

    public static void toggleTheme() {
        setTheme(!isDark);
    }

    public static void setTheme(boolean dark) {
        isDark = dark;
        try {
            if (isDark) {
                UIManager.setLookAndFeel(new FlatDarkLaf());
            } else {
                UIManager.setLookAndFeel(new FlatLightLaf());
            }
            setupGlobalFlatLafDefaults();
            FlatLaf.updateUI();

            for (ThemeChangeListener listener : new ArrayList<>(listeners)) {
                try {
                    listener.onThemeChanged(isDark);
                } catch (Exception ignored) {
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void addThemeChangeListener(ThemeChangeListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public static void removeThemeChangeListener(ThemeChangeListener listener) {
        listeners.remove(listener);
    }

    // Dynamic Getters based on active theme
    public static Color getPrimary() {
        return isDark ? DARK_PRIMARY : LIGHT_PRIMARY;
    }

    public static Color getAccent() {
        return isDark ? DARK_ACCENT : LIGHT_ACCENT;
    }

    public static Color getBackground() {
        return isDark ? DARK_BG : LIGHT_BG;
    }

    public static Color getSurface() {
        return isDark ? DARK_SURFACE : LIGHT_SURFACE;
    }

    public static Color getBorder() {
        return isDark ? DARK_BORDER : LIGHT_BORDER;
    }

    public static Color getTextPrimary() {
        return isDark ? DARK_TEXT_PRIMARY : LIGHT_TEXT_PRIMARY;
    }

    public static Color getTextSecondary() {
        return isDark ? DARK_TEXT_SECONDARY : LIGHT_TEXT_SECONDARY;
    }

    // Modern Button Styler
    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(LIGHT_PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        return btn;
    }

    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(isDark ? new Color(51, 65, 85) : new Color(241, 245, 249));
        btn.setForeground(isDark ? Color.WHITE : new Color(30, 41, 59));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        return btn;
    }

    public static JButton createThemeToggleButton(JFrame parentFrame) {
        JButton toggleBtn = new JButton(isDark ? "☀️ Light Mode" : "🌙 Dark Mode");
        toggleBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        toggleBtn.setFocusPainted(false);
        toggleBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        toggleBtn.setBackground(new Color(255, 255, 255, 40));
        toggleBtn.setForeground(Color.WHITE);
        toggleBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 80), 1, true),
                new EmptyBorder(5, 12, 5, 12)
        ));

        toggleBtn.addActionListener(e -> {
            toggleTheme();
            toggleBtn.setText(isDark ? "☀️ Light Mode" : "🌙 Dark Mode");
            if (parentFrame != null) {
                SwingUtilities.updateComponentTreeUI(parentFrame);
            }
        });

        addThemeChangeListener(dark -> {
            toggleBtn.setText(dark ? "☀️ Light Mode" : "🌙 Dark Mode");
        });

        return toggleBtn;
    }

    // Modern Table Styling
    public static void applyModernTableStyle(JTable table) {
        table.setRowHeight(38);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Center render column header
        DefaultTableCellRenderer headerRenderer = (DefaultTableCellRenderer) table.getTableHeader().getDefaultRenderer();
        headerRenderer.setHorizontalAlignment(SwingConstants.LEFT);
    }

    public enum ToastType {
        SUCCESS, INFO, WARNING, ERROR
    }

    public static void showToast(JFrame parent, String message, ToastType type) {
        if (parent == null) return;

        JWindow toast = new JWindow(parent);
        JPanel content = new JPanel(new BorderLayout(10, 0));
        
        Color bg;
        Color fg = Color.WHITE;
        String icon;

        switch (type) {
            case SUCCESS:
                bg = new Color(22, 101, 52);
                icon = "✅ ";
                break;
            case WARNING:
                bg = new Color(180, 83, 9);
                icon = "⚠️ ";
                break;
            case ERROR:
                bg = new Color(185, 28, 28);
                icon = "❌ ";
                break;
            case INFO:
            default:
                bg = new Color(29, 78, 216);
                icon = "ℹ️ ";
                break;
        }

        content.setBackground(bg);
        content.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 60), 1, true),
                new EmptyBorder(10, 18, 10, 18)
        ));

        JLabel label = new JLabel(icon + message);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(fg);
        content.add(label, BorderLayout.CENTER);

        toast.getContentPane().add(content);
        toast.pack();

        Point p = parent.getLocationOnScreen();
        int x = p.x + parent.getWidth() - toast.getWidth() - 30;
        int y = p.y + parent.getHeight() - toast.getHeight() - 40;
        toast.setLocation(x, y);
        toast.setAlwaysOnTop(true);
        toast.setVisible(true);

        Timer timer = new Timer(3000, e -> {
            toast.setVisible(false);
            toast.dispose();
        });
        timer.setRepeats(false);
        timer.start();
    }
}
