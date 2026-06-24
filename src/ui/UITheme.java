package ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;

/**
 * Strict black-and-white styling shared by every screen.
 * "Filled" (black background) marks the primary/active action,
 * "outline" (white background) marks a secondary/inactive one.
 */
final class UITheme {

    static final Color BLACK = Color.BLACK;
    static final Color WHITE = Color.WHITE;
    static final Color GRAY = Color.GRAY;

    static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 28);
    static final Font HEADER_FONT = new Font("SansSerif", Font.BOLD, 15);
    static final Font LABEL_FONT = new Font("SansSerif", Font.PLAIN, 14);
    static final Font FIELD_FONT = new Font("SansSerif", Font.PLAIN, 14);
    static final Font STATUS_FONT = new Font("SansSerif", Font.BOLD, 13);

    private UITheme() {
    }

    static Border fieldBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BLACK, 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12));
    }

    static JButton outlineButton(String text) {
        JButton button = new JButton(text);
        styleButton(button, WHITE, BLACK);
        return button;
    }

    static JButton primaryButton(String text) {
        JButton button = new JButton(text);
        styleButton(button, BLACK, WHITE);
        return button;
    }

    static void styleButton(JButton button, Color background, Color foreground) {
        button.setFont(LABEL_FONT);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BLACK, 1),
                BorderFactory.createEmptyBorder(10, 18, 10, 18)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
    }
}
