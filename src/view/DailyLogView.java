package view;

import model.entity.*;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.*;

/**
 * DailyLogView.java
 *
 * Builds the daily check-in table, owner and flow filters and record-action buttons. It exposes
 * input and selection events to DailyLogController and displays returned records.
 */
public final class DailyLogView extends GlassBackground {
    private static final String[] COLUMNS = {
        "ID", "User ID", "Date", "Flow", "Mood", "Pain / 10", "Notes"
    };
    private final RecordActions records = new RecordActions(COLUMNS);
    private final OwnerFilter owner;
    private final JComboBox<String> filter = new JComboBox<>();
    private final JButton apply = new JButton("Apply filters"),
            clear = new JButton("Reset filters");

    // Create the controls and arrange them on screen.
    public DailyLogView(boolean admin) {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(22, 28, 20, 28));
        owner = new OwnerFilter(admin);
        // Build filters separately from the record table so selection and actions stay clear.
        JPanel top = new JPanel(new BorderLayout());
        top.add(
                Ui.header("Daily Logs", "Track your daily flow, mood and pain."),
                BorderLayout.NORTH);
        JPanel filterFields = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 2));
        filterFields.add(new JLabel("User:"));
        filterFields.add(owner);
        filter.addItem("All");
        for (String value : Choices.FLOWS) filter.addItem(value);
        filterFields.add(new JLabel("Flow:"));
        filterFields.add(filter);
        JPanel filterActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        filterActions.add(apply);
        filterActions.add(clear);
        GlassPanel filters = Ui.filters(filterFields, filterActions);
        top.add(filters, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(records, BorderLayout.CENTER);
        Ui.polish(this);
    }

    // Fill the account choices with the records supplied by the controller.
    public void users(List<User> users) {
        owner.users(users);
    }

    public Integer owner() {
        return owner.owner();
    }

    public String filter() {
        if (filter.getSelectedIndex() <= 0) {
            return null;
        } else {
            return (String) filter.getSelectedItem();
        }
    }

    // Reset the selectors; the controller decides when to reload the displayed records.
    public void clearFilter() {
        owner.clear();
        filter.setSelectedIndex(0);
    }

    // Return the ID of the selected record, accounting for any table sorting.
    public int selectedId() {
        return records.selectedId();
    }

    // Update the screen using data supplied by the controller; this method does not query MySQL.
    public void display(List<DailyLog> values) {
        // Convert entity data into table cells; the controller supplies these authorized records.
        List<Object[]> rows = new ArrayList<>();
        for (DailyLog v : values) {
            rows.add(
                    new Object[] {
                        v.id(), v.userId(), v.date(), v.flow(), v.mood(), v.pain(), v.notes()
                    });
        }
        records.display(COLUMNS, rows);
    }

    // Disable actions during a background operation so repeated clicks do not start duplicate work.
    public void busy(boolean b) {
        // Lock presentation controls during loading; services still enforce access independently.
        records.busy(b);
        owner.busy(b);
        filter.setEnabled(!b);
        apply.setEnabled(!b);
        clear.setEnabled(!b);
    }

    // Register controller actions here; the view forwards clicks without doing database work.
    public void onApply(Runnable r) {
        apply.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        r.run();
                    }
                });
    }

    public void onClear(Runnable r) {
        clear.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        r.run();
                    }
                });
    }

    public void onAdd(Runnable r) {
        records.onAdd(r);
    }

    public void onUpdate(Runnable r) {
        records.onUpdate(r);
    }

    public void onDelete(Runnable r) {
        records.onDelete(r);
    }

    public void onView(Runnable r) {
        records.onView(r);
    }

    public void onById(Runnable r) {
        records.onById(r);
    }

    public void onRefresh(Runnable r) {
        records.onRefresh(r);
    }
}
