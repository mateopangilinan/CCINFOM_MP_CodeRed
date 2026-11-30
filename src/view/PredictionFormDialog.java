package view;

import model.entity.*;

import utilities.Dates;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;

import javax.swing.*;

/**
 * PredictionFormDialog.java
 *
 * Builds the form for manually adding or editing a saved period estimate. It exposes dates,
 * account and confidence-range input to the controller for validation and saving.
 */
public final class PredictionFormDialog extends JDialog {
    private final JComboBox<User> owner = new JComboBox<>();
    private final JTextField date = new JTextField(25),
            start = new JTextField(25),
            end = new JTextField(25),
            range = new JTextField("0");
    private final JButton save = new JButton("Save manual estimate");

    // Create the controls and arrange them on screen.
    public PredictionFormDialog(
            Window parent, List<User> users, Prediction prediction, LocalDate today) {
        super(parent, "", ModalityType.APPLICATION_MODAL);
        if (prediction == null) {
            setTitle("Add manual estimate");
        } else {
            setTitle("Update estimate #" + prediction.id());
        }
        for (User user : users) {
            owner.addItem(user);
        }
        if (prediction != null)
            for (User u : users) if (u.id() == prediction.userId()) owner.setSelectedItem(u);
        owner.setEnabled(prediction == null && users.size() > 1);
        JPanel fields = new JPanel(new GridLayout(0, 2, 10, 12));
        Ui.field(fields, "Account *", owner);
        Ui.field(fields, "Prediction date *", date);
        Ui.field(fields, "Predicted start *", start);
        Ui.field(fields, "Predicted end *", end);
        Ui.field(fields, "Variability ± days * (0 or more)", range);
        Ui.field(fields, "Method", new JLabel("Manual estimate (on save)"));
        date.setText(Dates.input(today));
        if (prediction != null) {
            date.setText(Dates.input(prediction.date()));
            date.setEditable(false);
            start.setText(Dates.input(prediction.start()));
            end.setText(Dates.input(prediction.end()));
            range.setText("" + prediction.range());
        }
        date.setToolTipText("For example: September 29, 2026 (yyyy-MM-dd also accepted)");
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

    public String date() {
        return date.getText();
    }

    public String start() {
        return start.getText();
    }

    public String end() {
        return end.getText();
    }

    public String range() {
        return range.getText();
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
