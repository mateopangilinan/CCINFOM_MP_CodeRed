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
 * PredictionView.java
 *
 * Builds the saved-estimates table, date and owner filters and manual-record and generation
 * buttons. PredictionController handles its events and supplies the records to display.
 */
public final class PredictionView extends GlassBackground {
    private static final String[] COLUMNS = {
        "ID", "User ID", "Prediction date", "Estimate start", "Estimate end", "Method", "± days"
    };
    private final RecordActions records = new RecordActions(COLUMNS, "Add manually");
    private final OwnerFilter owner;
    private final DateFilter date = new DateFilter();
    private final JButton apply = new JButton("Apply filters"),
            clear = new JButton("Reset filters");
    private final JButton generate = new JButton("Generate from history");

    // Create the controls and arrange them on screen.
    public PredictionView(boolean admin) {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(22, 28, 20, 28));
        owner = new OwnerFilter(admin);
        // Build filters separately from the record table so selection and actions stay clear.
        JPanel top = new JPanel(new BorderLayout());
        top.add(
                Ui.header("Cycle Predictions", "Save period estimates from your cycle history."),
                BorderLayout.NORTH);
        JPanel filterFields = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 2));
        filterFields.add(new JLabel("User:"));
        filterFields.add(owner);
        filterFields.add(date);
        JPanel filterActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        filterActions.add(apply);
        filterActions.add(clear);
        filterActions.add(Ui.hint("By prediction date"));
        GlassPanel filters = Ui.filters(filterFields, filterActions);
        JPanel controls = new JPanel(new BorderLayout(0, 4));
        controls.add(filters, BorderLayout.NORTH);
        JPanel generation = new JPanel(new FlowLayout(FlowLayout.LEFT));
        generate.putClientProperty("primary", true);
        generate.setToolTipText("Calculate and save an estimate using completed cycles");
        generation.add(generate);
        controls.add(generation, BorderLayout.SOUTH);
        top.add(controls, BorderLayout.CENTER);
        JLabel estimateNote =
                new JLabel(
                        "<html>Estimates only. ± days shows past variability, not"
                                + " probability.<br>One cycle cannot establish variability. Not for"
                                + " ovulation or contraception.</html>");
        estimateNote.setFont(Typography.font(Font.PLAIN, 11));
        estimateNote.setForeground(Ui.MUTED);
        estimateNote.setBorder(BorderFactory.createEmptyBorder(4, 0, 8, 0));
        top.add(estimateNote, BorderLayout.SOUTH);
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
    public void display(List<Prediction> values) {
        // Convert entity data into table cells; the controller supplies these authorized records.
        List<Object[]> rows = new ArrayList<>();
        for (Prediction v : values) {
            rows.add(
                    new Object[] {
                        v.id(), v.userId(), v.date(), v.start(), v.end(), v.method(), v.range()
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
        generate.setEnabled(!b);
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

    public void onGenerate(Runnable r) {
        generate.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        r.run();
                    }
                });
    }
}
