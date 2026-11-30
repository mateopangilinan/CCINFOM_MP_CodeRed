package view;

import model.entity.*;

import utilities.Dates;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.*;

/**
 * CycleFormDialog.java
 *
 * Builds the form for adding or editing cycle dates and notes and shows the calculated length
 * when available. Its controller reads the entered values and asks the service to save them.
 */
public final class CycleFormDialog extends JDialog {
    private final JComboBox<User> owner = new JComboBox<>();
    private final JTextField start = new JTextField(25),
            end = new JTextField(25),
            notes = new JTextField(25);
    private final JButton save = new JButton("Save");

    // Create the controls and arrange them on screen.
    public CycleFormDialog(Window parent, List<User> users, Cycle cycle) {
        super(parent, "", ModalityType.APPLICATION_MODAL);
        if (cycle == null) {
            setTitle("Add cycle");
        } else {
            setTitle("Update cycle #" + cycle.id());
        }
        for (User user : users) {
            owner.addItem(user);
        }
        if (cycle != null)
            for (User u : users) if (u.id() == cycle.userId()) owner.setSelectedItem(u);
        owner.setEnabled(cycle == null && users.size() > 1);
        Ui.limit(notes, 255);
        JPanel fields = new JPanel(new GridLayout(0, 2, 10, 12));
        Ui.field(fields, "Account *", owner);
        Ui.field(fields, "Start *", start);
        Ui.field(fields, "Period end (optional)", end);
        Ui.field(fields, "Notes (max 255, optional)", notes);
        String cycleLengthText = "Calculated / not enough data";
        if (cycle != null && cycle.length() != null) {
            cycleLengthText = cycle.length() + " days (calculated)";
        }
        Ui.field(fields, "Cycle length", new JLabel(cycleLengthText));
        if (cycle != null) {
            start.setText(Dates.input(cycle.start()));
            end.setText(Dates.input(cycle.end()));
            notes.setText(cycle.notes());
        }
        start.setToolTipText("For example: September 29, 2026 (yyyy-MM-dd also accepted)");
        end.setToolTipText("For example: September 29, 2026 (yyyy-MM-dd also accepted)");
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

    public int owner() {
        User u = (User) owner.getSelectedItem();
        if (u == null) {
            return 0;
        } else {
            return u.id();
        }
    }

    public String start() {
        return start.getText();
    }

    public String end() {
        return end.getText();
    }

    public String notes() {
        return notes.getText();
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
