package ui;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Simple black-outlined circle with a "$" mark, used as the MINIBANK logo. */
class LogoPanel extends JComponent {

    private final int diameter;

    LogoPanel(int diameter) {
        this.diameter = diameter;
        setPreferredSize(new Dimension(diameter, diameter));
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(UITheme.WHITE);
        g2.fillOval(0, 0, diameter - 1, diameter - 1);

        g2.setColor(UITheme.BLACK);
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(0, 0, diameter - 1, diameter - 1);

        g2.setFont(new Font("SansSerif", Font.BOLD, (int) (diameter * 0.45)));
        FontMetrics fm = g2.getFontMetrics();
        String text = "$";
        int x = (diameter - fm.stringWidth(text)) / 2;
        int y = (diameter - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(text, x, y);
        g2.dispose();
    }
}
