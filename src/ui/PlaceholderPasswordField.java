package ui;

import javax.swing.JPasswordField;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;

/** A JPasswordField that shows gray placeholder text inside the box when empty. */
class PlaceholderPasswordField extends JPasswordField {

    private final String placeholder;

    PlaceholderPasswordField(String placeholder) {
        this.placeholder = placeholder;
        setFont(UITheme.FIELD_FONT);
        setBorder(UITheme.fieldBorder());
        setBackground(UITheme.WHITE);
        setForeground(UITheme.BLACK);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getPassword().length != 0) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(UITheme.GRAY);
        g2.setFont(getFont());
        Insets insets = getInsets();
        FontMetrics fm = g2.getFontMetrics();
        int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(placeholder, insets.left, y);
        g2.dispose();
    }
}
