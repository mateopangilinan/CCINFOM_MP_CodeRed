package view;

import java.awt.*;

import javax.swing.*;

/**
 * GlassBackground.java
 *
 * Provides the shared white background panel used by application screens and dialogs. It
 * supplies appearance only and contains no navigation or record-management logic.
 */
public class GlassBackground extends JPanel {
    // Create the controls and arrange them on screen.
    public GlassBackground(LayoutManager layout) {
        super(layout);
        setBackground(Color.WHITE);
    }

    // Draw the component using a separate graphics copy, which is released after painting.
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(254, 224, 210, 100));
        g.fillOval(getWidth() - 370, -190, 540, 540);
        g.setColor(new Color(252, 146, 114, 36));
        g.fillOval(getWidth() - 240, getHeight() - 310, 420, 440);
        g.setColor(new Color(254, 224, 210, 70));
        g.fillOval(-210, getHeight() - 170, 400, 400);
        g.dispose();
    }
}
