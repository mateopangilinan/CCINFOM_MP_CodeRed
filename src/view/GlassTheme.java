package view;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.Collections;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.*;
import javax.swing.plaf.basic.*;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.text.JTextComponent;

/**
 * GlassTheme.java
 *
 * Configures Swing's shared fonts, colors and custom control painting. Its nested UI classes
 * give buttons, fields, lists and other standard controls the app's consistent appearance.
 */
public final class GlassTheme {
    private GlassTheme() {}

    // Set the common look and feel before creating any application screens.
    public static void install() {
        try {
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (UnsupportedLookAndFeelException e) {
            throw new IllegalStateException(e);
        }
        for (Object key : Collections.list(UIManager.getDefaults().keys()))
            if (UIManager.get(key) instanceof FontUIResource)
                UIManager.put(key, new FontUIResource(Typography.font(Font.PLAIN, 14)));
        UIManager.put("ButtonUI", ButtonUI.class.getName());
        UIManager.put("TextFieldUI", TextFieldUI.class.getName());
        UIManager.put("PasswordFieldUI", PasswordUI.class.getName());
        UIManager.put("ComboBoxUI", ComboUI.class.getName());
        UIManager.put("ScrollBarUI", ScrollUI.class.getName());
        UIManager.put("Label.foreground", Ui.INK);
        UIManager.put("TextField.foreground", Ui.INK);
        UIManager.put("PasswordField.foreground", Ui.INK);
        UIManager.put("TextField.caretForeground", Ui.ACTION);
        UIManager.put("PasswordField.caretForeground", Ui.ACTION);
        UIManager.put("TextField.selectionBackground", Ui.CORAL);
        UIManager.put("PasswordField.selectionBackground", Ui.CORAL);
        UIManager.put("TextArea.foreground", Ui.INK);
        UIManager.put("TextArea.background", new Color(255, 255, 255));
        UIManager.put("ComboBox.background", new Color(255, 255, 255, 90));
        UIManager.put("ComboBox.foreground", Ui.INK);
        UIManager.put("ComboBox.disabledForeground", Ui.MUTED);
        UIManager.put("ComboBox.disabledBackground", new Color(255, 239, 231));
        UIManager.put("ComboBox.selectionBackground", Ui.PEACH);
        UIManager.put("ComboBox.selectionForeground", Ui.INK);
        UIManager.put("Panel.background", Ui.SURFACE);
        UIManager.put("OptionPane.background", Ui.SURFACE);
        UIManager.put("OptionPane.messageForeground", Ui.INK);
        UIManager.put("OptionPane.buttonPadding", 12);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ToolTip.background", Ui.SURFACE);
        UIManager.put("ToolTip.foreground", Ui.INK);
    }

    public static class ButtonUI extends BasicButtonUI {
        public static ComponentUI createUI(JComponent c) {
            return new ButtonUI();
        }

        @Override
        public void installUI(JComponent c) {
            super.installUI(c);
            AbstractButton b = (AbstractButton) c;
            b.setOpaque(false);
            b.setContentAreaFilled(false);
            b.setBorder(new EmptyBorder(10, 12, 10, 12));
            b.setRolloverEnabled(true);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.setFont(Typography.medium(13));
            b.setForeground(Ui.INK);
        }

        @Override
        public void paint(Graphics graphics, JComponent c) {
            AbstractButton b = (AbstractButton) c;
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            String text = java.util.Objects.toString(b.getText(), "");
            boolean primary =
                    Boolean.TRUE.equals(b.getClientProperty("primary"))
                            || text.startsWith("Save")
                            || text.equals("Sign in");
            boolean danger = text.equals("Delete");
            boolean onAccent = Boolean.TRUE.equals(b.getClientProperty("onAccent"));
            int radius = 14;
            if (Boolean.TRUE.equals(b.getClientProperty("pill"))) {
                radius = Math.max(14, c.getHeight() - 3);
            }
            boolean over = b.getModel().isRollover(), down = b.getModel().isPressed();
            Color fill;
            if (primary) {
                fill = Ui.ACTION;
            } else if (danger) {
                fill = new Color(254, 224, 210, 110);
            } else {
                fill = new Color(255, 255, 255, 85);
            }
            if (over && b.isEnabled()) {
                if (primary) {
                    fill = new Color(197, 36, 30);
                } else if (danger) {
                    fill = new Color(255, 209, 190);
                } else {
                    fill = Color.WHITE;
                }
            }
            if (down && b.isEnabled()) {
                if (primary) {
                    fill = new Color(174, 31, 26);
                } else {
                    fill = Ui.PEACH;
                }
            }
            if (!b.isEnabled()) fill = new Color(255, 255, 255, 95);
            if (onAccent) {
                int alpha = 0;
                if (b.isEnabled() && (over || down)) {
                    alpha = 30;
                }
                fill = new Color(255, 255, 255, alpha);
            }
            g.setColor(fill);
            g.fillRoundRect(1, 1, c.getWidth() - 3, c.getHeight() - 3, radius, radius);
            if (primary && b.isEnabled()) {
                g.setColor(new Color(255, 255, 255, 90));
            } else {
                g.setColor(Ui.BORDER);
            }
            if (onAccent) {
                int alpha = 110;
                if (b.isEnabled()) {
                    alpha = 210;
                }
                g.setColor(new Color(255, 255, 255, alpha));
            }
            g.drawRoundRect(1, 1, c.getWidth() - 3, c.getHeight() - 3, radius, radius);
            if (!b.isEnabled()) {
                b.setForeground(Ui.FAINT);
            } else if (primary) {
                b.setForeground(Color.WHITE);
            } else if (danger) {
                b.setForeground(Ui.ACTION);
            } else {
                b.setForeground(Ui.INK);
            }
            if (onAccent) {
                if (b.isEnabled()) {
                    b.setForeground(Color.WHITE);
                } else {
                    b.setForeground(new Color(255, 255, 255, 150));
                }
            }
            if (b.hasFocus()) {
                g.setColor(Ui.CORAL);
                if (onAccent) g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(2));
                g.drawRoundRect(3, 3, c.getWidth() - 7, c.getHeight() - 7, radius, radius);
            }
            g.dispose();
            super.paint(graphics, c);
        }
    }

    // Paint the shared field background before the text itself is drawn.
    private static void field(Graphics graphics, JTextComponent c) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (c.isEnabled()) {
            g.setColor(new Color(255, 255, 255, 145));
        } else {
            g.setColor(new Color(255, 255, 255, 70));
        }
        int radius = 13;
        if (Boolean.TRUE.equals(c.getClientProperty("pill"))) {
            radius = Math.max(13, c.getHeight() - 3);
        }
        g.fillRoundRect(1, 1, c.getWidth() - 3, c.getHeight() - 3, radius, radius);
        if (c.hasFocus()) {
            g.setColor(Ui.CORAL);
            g.setStroke(new BasicStroke(1.5f));
        } else {
            g.setColor(Ui.BORDER);
            g.setStroke(new BasicStroke(1));
        }
        g.drawRoundRect(1, 1, c.getWidth() - 3, c.getHeight() - 3, radius, radius);
        g.dispose();
    }

    public static class TextFieldUI extends BasicTextFieldUI {
        public static ComponentUI createUI(JComponent c) {
            return new TextFieldUI();
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            getComponent().setOpaque(false);
            getComponent().setBorder(new EmptyBorder(11, 13, 11, 13));
        }

        @Override
        protected void paintSafely(Graphics g) {
            field(g, getComponent());
            super.paintSafely(g);
        }
    }

    public static class PasswordUI extends BasicPasswordFieldUI {
        public static ComponentUI createUI(JComponent c) {
            return new PasswordUI();
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            getComponent().setOpaque(false);
            getComponent().setBorder(new EmptyBorder(11, 13, 11, 13));
        }

        @Override
        protected void paintSafely(Graphics g) {
            field(g, getComponent());
            super.paintSafely(g);
        }
    }

    public static class ComboUI extends BasicComboBoxUI {
        public static ComponentUI createUI(JComponent c) {
            return new ComboUI();
        }

        @Override
        protected ListCellRenderer<Object> createRenderer() {
            return new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(
                        JList<?> list, Object value, int index, boolean selected, boolean focus) {
                    Object placeholder = comboBox.getClientProperty("placeholder");
                    Object displayedValue = value;
                    if (value == null && placeholder != null) {
                        displayedValue = placeholder;
                    }
                    super.getListCellRendererComponent(
                            list, displayedValue, index, selected, focus);
                    // Popup rows must erase previous text; only the closed field stays translucent.
                    setOpaque(index >= 0);
                    if (selected) {
                        setBackground(Ui.PEACH);
                    } else {
                        setBackground(Ui.SURFACE);
                    }
                    if (comboBox.isEnabled()) {
                        setForeground(Ui.INK);
                    } else {
                        setForeground(Ui.MUTED);
                    }
                    if (index >= 0) {
                        setBorder(new EmptyBorder(6, 8, 6, 8));
                    } else {
                        setBorder(new EmptyBorder(0, 8, 0, 8));
                    }
                    return this;
                }
            };
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup =
                    new BasicComboPopup(comboBox) {
                        @Override
                        protected int getPopupHeightForRowCount(int maxRowCount) {
                            // Match the fixed row height, rather than the renderer's smaller
                            // preferred height.
                            return Math.min(maxRowCount, comboBox.getItemCount())
                                            * list.getFixedCellHeight()
                                    + 2;
                        }

                        @Override
                        protected void configureList() {
                            super.configureList();
                            // An opaque popup prevents the page and old rows from bleeding through
                            // on repaint.
                            list.setOpaque(true);
                            list.setBackground(Ui.SURFACE);
                            list.setSelectionBackground(Ui.PEACH);
                            list.setSelectionForeground(Ui.INK);
                            list.setFixedCellHeight(36);
                        }
                    };
            popup.setOpaque(true);
            popup.setBackground(Ui.SURFACE);
            popup.setBorder(BorderFactory.createLineBorder(Ui.BORDER));
            return popup;
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            comboBox.setOpaque(false);
            comboBox.setBorder(new EmptyBorder(6, 8, 6, 5));
        }

        @Override
        protected JButton createArrowButton() {
            return new JButton() {
                {
                    setBorder(new EmptyBorder(0, 0, 0, 0));
                    setOpaque(false);
                }

                @Override
                public Dimension getPreferredSize() {
                    return new Dimension(22, 22);
                }

                @Override
                protected void paintComponent(Graphics graphics) {
                    Graphics2D g = (Graphics2D) graphics.create();
                    g.setRenderingHint(
                            RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    if (isEnabled()) {
                        g.setColor(Ui.MUTED);
                    } else {
                        g.setColor(Ui.FAINT);
                    }
                    g.setStroke(
                            new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int x = getWidth() / 2, y = getHeight() / 2;
                    g.drawLine(x - 4, y - 2, x, y + 2);
                    g.drawLine(x, y + 2, x + 4, y - 2);
                    g.dispose();
                }
            };
        }

        @Override
        public void paint(Graphics graphics, JComponent c) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (c.isEnabled()) {
                g.setColor(new Color(255, 255, 255, 100));
            } else {
                g.setColor(new Color(255, 255, 255, 55));
            }
            g.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 13, 13);
            g.setColor(Ui.BORDER);
            g.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 13, 13);
            g.dispose();
            super.paint(graphics, c);
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean focus) {}
    }

    public static class ScrollUI extends BasicScrollBarUI {
        public static ComponentUI createUI(JComponent c) {
            return new ScrollUI();
        }

        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(252, 146, 114, 165);
            trackColor = new Color(255, 255, 255, 0);
        }

        @Override
        protected JButton createDecreaseButton(int direction) {
            return empty();
        }

        @Override
        protected JButton createIncreaseButton(int direction) {
            return empty();
        }

        private JButton empty() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {}

        @Override
        protected void paintThumb(Graphics graphics, JComponent c, Rectangle r) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(thumbColor);
            g.fill(
                    new RoundRectangle2D.Double(
                            r.x + 2,
                            r.y + 2,
                            Math.max(4, r.width - 4),
                            Math.max(4, r.height - 4),
                            8,
                            8));
            g.dispose();
        }
    }
}
