package view;

import model.entity.*;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.*;

/**
 * SymptomFormDialog.java
 *
 * Builds the symptom form with a linked-log selector, symptom type and severity. It uses
 * permitted log choices supplied by the controller and leaves saving to the service.
 */
public final class SymptomFormDialog extends JDialog {
    private final JComboBox<DailyLog> log = new JComboBox<>();
    private final JComboBox<String> type = new JComboBox<>(Choices.SYMPTOMS);
    private final JTextField severity = new JTextField("1");
    private final JButton save = new JButton("Save");

    // Create the controls and arrange them on screen.
    public SymptomFormDialog(
            Window parent, List<DailyLog> logs, List<User> users, Symptom symptom) {
        super(parent, "", ModalityType.APPLICATION_MODAL);
        if (symptom == null) {
            setTitle("Add symptom");
        } else {
            setTitle("Update symptom #" + symptom.id());
        }
        for (DailyLog dailyLog : logs) {
            log.addItem(dailyLog);
        }
        log.setRenderer(
                new DefaultListCellRenderer() {
                    @Override
                    public Component getListCellRendererComponent(
                            JList<?> list,
                            Object value,
                            int index,
                            boolean selected,
                            boolean focus) {
                        super.getListCellRendererComponent(list, value, index, selected, focus);
                        if (value instanceof DailyLog l) {
                            String name = "User";
                            for (User user : users) {
                                if (user.id() == l.userId()) {
                                    name = user.name();
                                    break;
                                }
                            }
                            setText(
                                    name
                                            + " (#"
                                            + l.userId()
                                            + ") | "
                                            + Ui.display(l.date())
                                            + " | Log #"
                                            + l.id());
                        }
                        return this;
                    }
                });
        JPanel fields = new JPanel(new GridLayout(0, 2, 10, 12));
        Ui.field(fields, "Daily log * (owner / date)", log);
        Ui.field(fields, "Symptom *", type);
        Ui.field(fields, "Severity * (1–5)", severity);
        if (symptom != null) {
            for (DailyLog l : logs) if (l.id() == symptom.logId()) log.setSelectedItem(l);
            type.setSelectedItem(symptom.type());
            severity.setText("" + symptom.severity());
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

    public int logId() {
        DailyLog l = (DailyLog) log.getSelectedItem();
        if (l == null) {
            return 0;
        } else {
            return l.id();
        }
    }

    public String type() {
        return (String) type.getSelectedItem();
    }

    public String severity() {
        return severity.getText();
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
