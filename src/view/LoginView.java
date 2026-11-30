package view;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.*;

/**
 * LoginView.java
 *
 * Builds the sign-in form and registration button using the app's shared styling. It exposes
 * entered credentials and click events to LoginController without authenticating users itself.
 */
public final class LoginView extends GlassBackground {
    private final JTextField email = new JTextField(20);
    private final JPasswordField password = new JPasswordField(20);
    private final JButton login = new JButton("Sign in"), register = new JButton("Sign up");
    private final JLabel status = new JLabel(" ", SwingConstants.CENTER);

    // Create the controls and arrange them on screen.
    public LoginView() {
        super(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));
        Ui.limit(email, 100);
        Ui.limit(password, 128);
        email.putClientProperty("pill", true);
        password.putClientProperty("pill", true);
        email.setBorder(BorderFactory.createEmptyBorder(13, 18, 13, 18));
        password.setBorder(BorderFactory.createEmptyBorder(13, 18, 13, 18));
        login.putClientProperty("pill", true);
        login.setFont(Typography.bold(14));
        login.setPreferredSize(new Dimension(210, 48));
        register.putClientProperty("pill", true);
        register.putClientProperty("onAccent", true);
        register.setFont(Typography.bold(14));
        register.setPreferredSize(new Dimension(184, 48));
        JPanel card = new LoginCard();
        GridBagConstraints split = new GridBagConstraints();
        split.fill = GridBagConstraints.BOTH;
        split.weighty = 1;
        split.weightx = .56;
        card.add(signInPanel(), split);
        split.gridx = 1;
        split.weightx = .44;
        card.add(signUpPanel(), split);
        GridBagConstraints fill = new GridBagConstraints();
        fill.fill = GridBagConstraints.BOTH;
        fill.weightx = 1;
        fill.weighty = 1;
        add(card, fill);
        Ui.polish(this);
        password.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        login.doClick();
                    }
                });
    }

    private JPanel signInPanel() {
        JPanel area = new JPanel(new GridBagLayout());
        area.setOpaque(false);
        area.setBorder(BorderFactory.createEmptyBorder(16, 28, 16, 28));
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints row = new GridBagConstraints();
        row.gridx = 0;
        row.weightx = 1;
        row.fill = GridBagConstraints.HORIZONTAL;
        row.anchor = GridBagConstraints.WEST;
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        brand.setOpaque(false);
        brand.add(Ui.brand(48));
        row.insets = new Insets(0, 0, 16, 0);
        form.add(brand, row);
        JLabel title = new JLabel("Sign in", SwingConstants.CENTER);
        title.setFont(Typography.bold(34));
        title.setForeground(Ui.INK);
        row.gridy = 1;
        row.insets = new Insets(0, 0, 18, 0);
        form.add(title, row);
        JLabel emailLabel = new JLabel("Email");
        emailLabel.setFont(Typography.bold(13));
        emailLabel.setLabelFor(email);
        row.gridy = 2;
        row.insets = new Insets(0, 0, 8, 0);
        form.add(emailLabel, row);
        row.gridy = 3;
        row.insets = new Insets(0, 0, 18, 0);
        form.add(email, row);
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(Typography.bold(13));
        passwordLabel.setLabelFor(password);
        row.gridy = 4;
        row.insets = new Insets(0, 0, 8, 0);
        form.add(passwordLabel, row);
        row.gridy = 5;
        row.insets = new Insets(0, 0, 18, 0);
        form.add(password, row);
        JPanel action = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        action.setOpaque(false);
        action.add(login);
        row.gridy = 6;
        row.insets = new Insets(0, 0, 0, 0);
        form.add(action, row);
        status.setFont(Typography.font(Font.PLAIN, 12));
        status.setForeground(Ui.MUTED);
        row.gridy = 7;
        row.insets = new Insets(10, 0, 0, 0);
        form.add(status, row);
        form.setPreferredSize(new Dimension(350, form.getPreferredSize().height));
        area.add(form);
        return area;
    }

    private JPanel signUpPanel() {
        JPanel area = new RegistrationPanel();
        area.setBorder(BorderFactory.createEmptyBorder(28, 38, 28, 30));
        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);
        GridBagConstraints row = new GridBagConstraints();
        row.gridx = 0;
        row.fill = GridBagConstraints.HORIZONTAL;
        row.weightx = 1;
        JLabel title = new JLabel("Hello, friend.", SwingConstants.CENTER);
        title.setFont(Typography.bold(32));
        title.setForeground(Color.WHITE);
        row.insets = new Insets(0, 0, 16, 0);
        content.add(title, row);
        JLabel text = new JLabel("Create an account to start tracking.", SwingConstants.CENTER);
        text.setFont(Typography.font(Font.PLAIN, 14));
        text.setForeground(Color.WHITE);
        row.gridy = 1;
        row.insets = new Insets(0, 0, 28, 0);
        content.add(text, row);
        JPanel action = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        action.setOpaque(false);
        action.add(register);
        row.gridy = 2;
        row.insets = new Insets(0, 0, 0, 0);
        content.add(action, row);
        area.add(content);
        return area;
    }

    public String email() {
        return email.getText();
    }

    public char[] password() {
        return password.getPassword();
    }

    public void clearPassword() {
        password.setText("");
    }

    // Register controller actions here; the view forwards clicks without doing database work.
    public void onLogin(Runnable action) {
        login.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        action.run();
                    }
                });
    }

    public void onRegister(Runnable action) {
        register.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        action.run();
                    }
                });
    }

    // Disable actions during a background operation so repeated clicks do not start duplicate work.
    public void busy(boolean busy) {
        login.setEnabled(!busy);
        register.setEnabled(!busy);
        if (busy) {
            status.setText("Signing in…");
        } else {
            status.setText(" ");
        }
    }

    private static final class LoginCard extends JPanel {
        LoginCard() {
            super(new GridBagLayout());
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Color.WHITE);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 28, 28);
            g.setColor(Ui.BORDER);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 28, 28);
            g.dispose();
        }

        @Override
        protected void paintChildren(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.clip(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 28, 28));
            super.paintChildren(g);
            g.dispose();
        }
    }

    private static final class RegistrationPanel extends JPanel {
        RegistrationPanel() {
            super(new GridBagLayout());
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            double w = getWidth(), h = getHeight(), curve = Math.min(w * .62, h * .45);
            Path2D shape = new Path2D.Double();
            shape.moveTo(curve, 0);
            shape.lineTo(w, 0);
            shape.lineTo(w, h);
            shape.lineTo(curve, h);
            shape.curveTo(curve * .36, h, 0, h - curve * .36, 0, h - curve);
            shape.lineTo(0, curve);
            shape.curveTo(0, curve * .36, curve * .36, 0, curve, 0);
            shape.closePath();
            g.setColor(Ui.RED);
            g.fill(shape);
            g.dispose();
        }
    }
}
