package view;

import model.entity.*;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.*;
import java.time.format.TextStyle;
import java.util.*;
import java.util.List;

import javax.swing.*;

/**
 * ReportView.java
 *
 * Builds the report selectors, date and owner filters and results table. It exposes report
 * requests to ReportController and displays the headings and rows returned by the model.
 */
public final class ReportView extends GlassBackground {
    private final JComboBox<String> report =
            new JComboBox<>(
                    new String[] {
                        "User Activity",
                        "Cycle Regularity",
                        "Monthly Symptom",
                        "Prediction Accuracy"
                    });
    private final JComboBox<Integer> year = new JComboBox<>();
    private final JComboBox<String> month = new JComboBox<>();
    private final OwnerFilter owner;
    private final JButton generate = new JButton("Run report"),
            details = new JButton("View matches");
    private final JTable table = Ui.table();
    private final JLabel note = Ui.hint("Choose a report and period, then Run report.");
    private final JLabel reportHelp = Ui.hint(" ");
    private LocalDate today;

    // Create the controls and arrange them on screen.
    public ReportView(boolean admin, LocalDate today) {
        super(new BorderLayout(10, 10));
        this.today = today;
        owner = new OwnerFilter(admin);
        setBorder(BorderFactory.createEmptyBorder(26, 28, 24, 28));
        JPanel top = new JPanel(new BorderLayout());
        top.add(
                Ui.header("Reports", "Explore your activity, cycle patterns and saved estimates."),
                BorderLayout.NORTH);
        JPanel options = new JPanel(new FlowLayout(FlowLayout.LEFT));
        options.add(new JLabel("Report:"));
        options.add(report);
        options.add(new JLabel("Year:"));
        options.add(year);
        for (Month m : Month.values())
            month.addItem(m.getDisplayName(TextStyle.FULL, Locale.ENGLISH));
        month.setSelectedIndex(today.getMonthValue() - 1);
        options.add(month);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(new JLabel("User:"));
        actions.add(owner);
        generate.putClientProperty("primary", true);
        details.setToolTipText("See the actual cycle matched to each prediction");
        actions.add(generate);
        actions.add(details);

        GlassPanel controls = new GlassPanel(new GridLayout(0, 1));
        controls.setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));
        controls.add(options);
        controls.add(actions);
        JPanel explanation = new JPanel(new FlowLayout(FlowLayout.LEFT));
        explanation.add(reportHelp);
        controls.add(explanation);
        top.add(controls, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);
        GlassPanel results = new GlassPanel(new BorderLayout());
        results.setBorder(BorderFactory.createEmptyBorder(10, 8, 14, 8));
        results.add(new JScrollPane(table), BorderLayout.CENTER);
        add(results, BorderLayout.CENTER);
        add(note, BorderLayout.SOUTH);
        report.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        selection();
                        clearResults();
                    }
                });
        year.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        clearResults();
                    }
                });
        month.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        clearResults();
                    }
                });
        owner.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        clearResults();
                    }
                });
        selection();
        clearResults();
        Ui.polish(this);
    }

    // Enable row actions only when a record is selected and no operation is running.
    private void selection() {
        boolean monthly = report.getSelectedIndex() == 0 || report.getSelectedIndex() == 2;
        month.setEnabled(monthly);
        details.setEnabled(report.getSelectedIndex() == 3);
        if (monthly) {
            month.setToolTipText("Report month");
        } else {
            month.setToolTipText("This report uses the full selected year");
        }
        reportHelp.setText(
                switch (report.getSelectedIndex()) {
                    case 0 -> "Daily check-ins per account for the selected month.";
                    case 1 -> "Cycle length and variation for the full selected year.";
                    case 2 -> "Symptom counts and severity for the selected month.";
                    default -> "Saved predictions and their matching accuracy for the full year.";
                });
    }

    private void clearResults() {
        Ui.rows(table, new String[] {"Report results"}, List.of());
        note.setText("Choose Run report to see results for these selections.");
    }

    public String report() {
        return (String) report.getSelectedItem();
    }

    public Integer year() {
        return (Integer) year.getSelectedItem();
    }

    public Integer month() {
        return month.getSelectedIndex() + 1;
    }

    public Integer owner() {
        return owner.owner();
    }

    public void options(List<User> users, Collection<Integer> years) {
        owner.users(users);
        Integer old = year();
        year.removeAllItems();
        for (Integer availableYear : new TreeSet<>(years).descendingSet()) {
            year.addItem(availableYear);
        }
        if (old == null) {
            year.setSelectedItem(today.getYear());
        } else {
            year.setSelectedItem(old);
        }
    }

    // Update the screen using data supplied by the controller; this method does not query MySQL.
    public void display(ReportData data, String description) {
        Ui.rows(table, data.columns(), data.rows());
        note.setText(
                "<html>As of "
                        + Ui.display(today)
                        + ". "
                        + description
                        + " Absent means appear as —.</html>");
    }

    public void asOf(LocalDate date) {
        this.today = date;
    }

    public void details(ReportData data) {
        JTable t = Ui.table();
        Ui.rows(t, data.columns(), data.rows());
        JScrollPane scroll = new JScrollPane(t);
        scroll.setPreferredSize(new Dimension(1000, 420));
        Ui.showComponentDialog(this, scroll, "Prediction matches — as of " + Ui.display(today));
    }

    // Disable actions during a background operation so repeated clicks do not start duplicate work.
    public void busy(boolean b) {
        generate.setEnabled(!b);

        report.setEnabled(!b);
        year.setEnabled(!b);
        month.setEnabled(!b);
        owner.busy(b);
        details.setEnabled(!b && report.getSelectedIndex() == 3);
        if (!b) selection();
    }

    // Register controller actions here; the view forwards clicks without doing database work.
    public void onGenerate(Runnable r) {
        generate.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        r.run();
                    }
                });
    }

    public void onDetails(Runnable r) {
        details.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        r.run();
                    }
                });
    }
}
