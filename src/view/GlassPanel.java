package view;

import java.awt.*;

import javax.swing.*;

/**
 * GlassPanel.java
 *
 * Paints the rounded translucent surface and subtle borders used for cards and forms. Other view
 * classes place their controls inside this panel using ordinary Swing layouts.
 */
public final class GlassPanel extends JPanel {
    private final int radius;

    // Create the controls and arrange them on screen.
    public GlassPanel(LayoutManager layout) {
        this(layout, 26);
    }

    // Create the controls and arrange them on screen; listeners only notify the controller.
    public GlassPanel(LayoutManager layout, int radius) {
        super(layout);
        this.radius = radius;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
    }

    // Draw the component using a separate graphics copy, which is released after painting.
    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // Paint only the exposed shadow edge so it does not muddy the translucent fill.
        java.awt.geom.Area shadow =
                new java.awt.geom.Area(
                        new java.awt.geom.RoundRectangle2D.Double(
                                1, 5, getWidth() - 3, getHeight() - 7, radius, radius));
        shadow.subtract(
                new java.awt.geom.Area(
                        new java.awt.geom.RoundRectangle2D.Double(
                                1, 1, getWidth() - 3, getHeight() - 7, radius, radius)));
        g.setColor(new Color(111, 91, 83, 18));
        g.fill(shadow);
        g.setColor(new Color(255, 255, 255, 140));
        g.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 7, radius, radius);
        g.setColor(new Color(255, 255, 255, 245));
        g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 7, radius, radius);
        g.setColor(new Color(227, 204, 194, 115));
        g.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 9, radius - 2, radius - 2);
        g.dispose();
        super.paintComponent(graphics);
    }
}
