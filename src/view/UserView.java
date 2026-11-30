package view;

import model.entity.*;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.swing.*;

/**
 * UserView.java
 *
 * Builds the account table, registration-date filters and record-action buttons. It exposes
 * selections and events to UserController and displays the records that controller supplies.
 */
public final class UserView extends GlassBackground {
    private static final String[] COLUMNS = {
        "ID", "Name", "Email", "Average cycle", "Average period", "Registered", "Role"
    };
    private final RecordActions records = new RecordActions(COLUMNS);
    private final OwnerFilter owner;
    private final DateFilter date = new DateFilter();
    private final JButton apply = new JButton("Apply filters"),
            clear = new JButton("Reset filters");

    // Create the controls and arrange them on screen.
    public UserView(boolean admin) {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(22, 28, 20, 28));
        owner = new OwnerFilter(admin);
        // Build filters separately from the record table so selection and actions stay clear.
        JPanel top = new JPanel(new BorderLayout());
        top.add(Ui.header("Users", "Manage account details and access."), BorderLayout.NORTH);
        JPanel filterFields = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 2));
        filterFields.add(new JLabel("User:"));
        filterFields.add(owner);
        filterFields.add(date);
        JPanel filterActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        filterActions.add(apply);
        filterActions.add(clear);
        filterActions.add(Ui.hint("By registration date"));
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

    public Integer year() {
        return date.year();
    }

    public Integer month() {
        return date.month();
    }

    // Refresh the available years while keeping the current selection where possible.
    public void years(Collection<Integer> values) {
        date.years(values);
    }

    // Reset the selectors; the controller decides when to reload the displayed records.
    public void clearFilter() {
        owner.clear();
        date.clear();
    }

    // Return the ID of the selected record, accounting for any table sorting.
    public int selectedId() {
        return records.selectedId();
    }

    // Update the screen using data supplied by the controller; this method does not query MySQL.
    public void display(List<User> values) {
        // Convert entity data into table cells; the controller supplies these authorized records.
        List<Object[]> rows = new ArrayList<>();
        for (User v : values) {
            rows.add(
                    new Object[] {
                        v.id(),
                        v.name(),
                        v.email(),
                        v.avgCycleLength(),
                        v.avgPeriodLength(),
                        v.createdAt(),
                        v.role()
                    });
        }
        records.display(COLUMNS, rows);
    }

    // Disable actions during a background operation so repeated clicks do not start duplicate work.
    public void busy(boolean b) {
        // Lock presentation controls during loading; services still enforce access independently.
        records.busy(b);
        owner.busy(b);
        date.busy(b);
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
