package view;

import model.entity.*;

import utilities.Dates;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.*;

/**
 * DailyLogFormDialog.java
 *
 * Builds the form for daily check-in dates, flow, mood, pain and notes. It supplies the entered
 * values and Save event to the controller without accessing the database.
 */
public final class DailyLogFormDialog extends JDialog {
    private final JComboBox<User> owner = new JComboBox<>();
    private final JTextField date = new JTextField(25),
            pain = new JTextField("0"),
            notes = new JTextField(25);
    private final JComboBox<String> flow = new JComboBox<>(Choices.FLOWS),
            mood = new JComboBox<>(Choices.MOODS);
    private final JButton save = new JButton("Save");

    // Create the controls and arrange them on screen.
    public DailyLogFormDialog(Window parent, List<User> users, DailyLog log) {
        super(parent, "", ModalityType.APPLICATION_MODAL);
        if (log == null) {
            setTitle("Add daily log");
        } else {
            setTitle("Update daily log #" + log.id());
        }
        for (User user : users) {
            owner.addItem(user);
        }
        if (log != null) for (User u : users) if (u.id() == log.userId()) owner.setSelectedItem(u);
        owner.setEnabled(log == null && users.size() > 1);
        Ui.limit(notes, 255);
        JPanel fields = new JPanel(new GridLayout(0, 2, 10, 12));
        Ui.field(fields, "Account *", owner);
        Ui.field(fields, "Date *", date);
        Ui.field(fields, "Flow *", flow);
        Ui.field(fields, "Mood *", mood);
        Ui.field(fields, "Pain * (0–10)", pain);
        Ui.field(fields, "Notes (max 255, optional)", notes);
        if (log != null) {
            date.setText(Dates.input(log.date()));
            flow.setSelectedItem(log.flow());
            mood.setSelectedItem(log.mood());
            pain.setText("" + log.pain());
            notes.setText(log.notes());
        }
        date.setToolTipText("For example: September 29, 2026 (yyyy-MM-dd also accepted)");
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

    public String date() {
        return date.getText();
    }

    public String flow() {
        return (String) flow.getSelectedItem();
    }

    public String mood() {
        return (String) mood.getSelectedItem();
    }

    public String pain() {
        return pain.getText();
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
