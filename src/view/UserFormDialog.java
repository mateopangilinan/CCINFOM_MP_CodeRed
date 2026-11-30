package view;

import model.entity.User;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;

/**
 * UserFormDialog.java
 *
 * Builds the registration or account-editing form, including the relevant password fields. It
 * exposes the entered values and Save event to a controller rather than saving an account itself.
 */
public final class UserFormDialog extends JDialog {
    private final JTextField name = new JTextField(28), email = new JTextField(28);
    private final JPasswordField password = new JPasswordField(28),
            confirmation = new JPasswordField(28),
            current = new JPasswordField(28);
    private final JComboBox<String> role = new JComboBox<>(new String[] {"user", "admin"});
    private final JButton save = new JButton("Save");

    // Create the controls and arrange them on screen.
    public UserFormDialog(Window parent, User user, boolean admin, boolean registration) {
        super(parent, "", ModalityType.APPLICATION_MODAL);
        if (registration) {
            setTitle("Register");
        } else if (user == null) {
            setTitle("Add user");
        } else {
            setTitle("Update user #" + user.id());
        }
        Ui.limit(name, 100);
        Ui.limit(email, 100);
        Ui.limit(password, 128);
        Ui.limit(confirmation, 128);
        Ui.limit(current, 128);
        JPanel fields = new JPanel(new GridLayout(0, 2, 10, 12));
        Ui.field(fields, "Name * (max 100)", name);
        Ui.field(fields, "Email * (max 100)", email);
        String passwordLabel = "New password (blank = keep)";
        if (user == null) {
            passwordLabel = "Password * (12–128)";
        }
        Ui.field(fields, passwordLabel, password);
        if (registration) Ui.field(fields, "Confirm password *", confirmation);
        if (user != null) Ui.field(fields, "Current password (self change)", current);
        if (!registration) {
            Ui.field(fields, "Role", role);
            role.setEnabled(admin);
        }
        if (user != null) {
            name.setText(user.name());
            email.setText(user.email());
            role.setSelectedItem(user.role());
            Ui.field(
                    fields,
                    "ID / registered (read-only)",
                    new JLabel(user.id() + " / " + Ui.display(user.createdAt())));
            Ui.field(
                    fields,
                    "Averages (calculated)",
                    new JLabel(
                            Ui.display(user.avgCycleLength())
                                    + " / "
                                    + Ui.display(user.avgPeriodLength())));
        }
        Ui.finish(
                this,
                fields,
                save,
                new Runnable() {
                    @Override
                    public void run() {
                        dispose();
                    }
                });
    }

    public String nameInput() {
        return name.getText();
    }

    public String email() {
        return email.getText();
    }

    public String role() {
        return (String) role.getSelectedItem();
    }

    public char[] password() {
        return password.getPassword();
    }

    public char[] confirmation() {
        return confirmation.getPassword();
    }

    public char[] currentPassword() {
        return current.getPassword();
    }

    // Register controller actions here; the view forwards clicks without doing database work.
    public void onSave(Runnable r) {
        save.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        r.run();
                    }
                });
    }

    // Disable actions during a background operation so repeated clicks do not start duplicate work.
    public void busy(boolean b) {
        save.setEnabled(!b);
    }
}
