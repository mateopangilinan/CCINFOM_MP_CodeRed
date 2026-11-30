package view;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.*;
import java.util.*;

import javax.swing.*;

/**
 * Sidebar.java
 *
 * Builds the persistent navigation panel with branding, account information and sign-out. It
 * highlights the current screen and forwards navigation clicks to actions supplied by the
 * controller.
 */
public final class Sidebar extends JPanel {
    private final Map<String, JButton> buttons = new LinkedHashMap<>();
    private final JButton logout = new JButton("Sign out");

    // Create the controls and arrange them on screen.
    public Sidebar(String name, String role) {
        super(new BorderLayout(0, 24));
        setPreferredSize(new Dimension(208, 0));
        setOpaque(false);
        setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 0, 1, Ui.BORDER),
                        BorderFactory.createEmptyBorder(24, 14, 16, 14)));
        JPanel top = new JPanel(new BorderLayout(0, 24));
        top.setOpaque(false);
        JLabel brand = Ui.brand();
        brand.setHorizontalAlignment(SwingConstants.CENTER);
        brand.setIconTextGap(6);
        top.add(brand, BorderLayout.NORTH);
        JPanel navigation = new JPanel();
        navigation.setOpaque(false);
        navigation.setLayout(new BoxLayout(navigation, BoxLayout.Y_AXIS));

        for (String screen :
                new String[] {
                    "Home",
                    "Users",
                    "Cycles",
                    "Daily Logs",
                    "Symptoms",
                    "Cycle Predictions",
                    "Reports"
                }) {
            JButton button = new NavigationButton(screen);
            buttons.put(screen, button);
            navigation.add(button);
            navigation.add(Box.createVerticalStrut(4));
        }
        top.add(navigation, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);
        JPanel account = new JPanel(new BorderLayout(0, 12));
        account.setOpaque(false);
        account.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(1, 0, 0, 0, Ui.BORDER),
                        BorderFactory.createEmptyBorder(18, 6, 0, 6)));
        JPanel identity = new JPanel(new GridLayout(0, 1, 0, 5));
        identity.setOpaque(false);

        JLabel displayName = new JLabel(name);
        displayName.setFont(Typography.font(Font.BOLD, 14));
        displayName.setToolTipText(name);
        identity.add(displayName);
        JLabel accountRole = new JLabel("Personal account");
        if (role.equals("admin")) {
            accountRole.setText("Administrator");
        }
        accountRole.setForeground(Ui.MUTED);
        accountRole.setFont(Typography.font(Font.PLAIN, 12));
        identity.add(accountRole);
        account.add(identity, BorderLayout.CENTER);
        account.add(logout, BorderLayout.SOUTH);
        add(account, BorderLayout.SOUTH);
        select("Home");
    }

    // Register controller actions here; the view forwards clicks without doing database work.
    public void onNavigate(String name, Runnable action) {
        buttons.get(name)
                .addActionListener(
                        new ActionListener() {
                            @Override
                            public void actionPerformed(ActionEvent e) {
                                action.run();
                            }
                        });
    }

    // Draw the component using a separate graphics copy, which is released after painting.
    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(254, 224, 210, 85));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(new Color(255, 255, 255, 100));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(new Color(255, 255, 255, 230));
        g.drawLine(getWidth() - 2, 0, getWidth() - 2, getHeight());
        g.dispose();
        super.paintComponent(graphics);
    }

    public void onLogout(Runnable action) {
        logout.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        action.run();
                    }
                });
    }

    public void select(String screen) {
        for (Map.Entry<String, JButton> entry : buttons.entrySet()) {
            entry.getValue().setSelected(entry.getKey().equals(screen));
        }
    }

    // Disable actions during a background operation so repeated clicks do not start duplicate work.
    public void busy(boolean busy) {
        for (JButton button : buttons.values()) {
            button.setEnabled(!busy);
        }
        logout.setEnabled(!busy);
    }

    private static final class NavigationButton extends JButton {
        NavigationButton(String name) {
            super();
            if (name.equals("Home")) {
                setText("Dashboard");
            } else {
                setText(name);
            }
            setAlignmentX(LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setPreferredSize(new Dimension(180, 40));
            setOpaque(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setRolloverEnabled(true);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (isSelected() || getModel().isRollover()) {
                if (isSelected()) {
                    g.setColor(Ui.PEACH);
                } else {
                    g.setColor(new Color(255, 255, 255, 180));
                }
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
            if (!isEnabled()) {
                g.setColor(Ui.FAINT);
            } else if (isSelected()) {
                g.setColor(Ui.ACTION);
            } else {
                g.setColor(Ui.MUTED);
            }
            g.translate(13, (getHeight() - 22) / 2);
            g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            symbol(g, getText());
            g.translate(-13, -(getHeight() - 22) / 2);
            int style = Font.PLAIN;
            if (isSelected()) {
                style = Font.BOLD;
            }
            g.setFont(Typography.font(style, 14));
            FontMetrics metrics = g.getFontMetrics();
            g.drawString(
                    getText(), 44, (getHeight() + metrics.getAscent() - metrics.getDescent()) / 2);
            if (hasFocus()) {
                g.setColor(Ui.CORAL);
                g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 12, 12);
            }
            g.dispose();
        }

        private void symbol(Graphics2D g, String name) {
            switch (name) {
                case "Dashboard" -> {
                    Path2D house = new Path2D.Double();
                    house.moveTo(2, 10);
                    house.lineTo(11, 2);
                    house.lineTo(20, 10);
                    g.draw(house);
                    g.drawLine(5, 9, 5, 20);
                    g.drawLine(17, 9, 17, 20);
                    g.drawLine(5, 20, 17, 20);
                }
                case "Users" -> {
                    g.drawOval(7, 1, 8, 8);
                    g.draw(new Arc2D.Double(3, 11, 16, 14, 0, 180, Arc2D.OPEN));
                }
                case "Cycles" -> {
                    g.drawRoundRect(2, 4, 18, 16, 4, 4);
                    g.drawLine(2, 10, 20, 10);
                    g.drawLine(7, 1, 7, 6);
                    g.drawLine(15, 1, 15, 6);
                }
                case "Daily Logs" -> {
                    g.drawRoundRect(4, 2, 15, 18, 3, 3);
                    g.drawLine(8, 7, 15, 7);
                    g.drawLine(8, 11, 15, 11);
                    g.drawLine(8, 15, 15, 15);
                }
                case "Symptoms" -> {
                    g.drawOval(2, 2, 18, 18);
                    g.drawLine(7, 11, 15, 11);
                    g.drawLine(11, 7, 11, 15);
                }
                case "Cycle Predictions" -> {
                    g.draw(new Arc2D.Double(2, 2, 18, 18, 35, 295, Arc2D.OPEN));
                    g.drawLine(18, 2, 20, 8);
                    g.drawLine(20, 8, 14, 7);
                    g.drawLine(11, 6, 11, 12);
                    g.drawLine(11, 12, 15, 14);
                }
                default -> {
                    g.drawLine(2, 20, 21, 20);
                    g.drawLine(5, 15, 5, 10);
                    g.drawLine(11, 15, 11, 3);
                    g.drawLine(17, 15, 17, 7);
                }
            }
        }
    }
}
