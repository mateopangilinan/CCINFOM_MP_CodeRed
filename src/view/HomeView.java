package view;

import model.entity.*;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.swing.*;

/**
 * HomeView.java
 *
 * Builds the dashboard cards, recent-log table and navigation shortcuts. It displays account
 * statistics and logs supplied by HomeController without querying the database.
 */
public final class HomeView extends GlassBackground {
    private final JLabel cycleAverage = value(), periodAverage = value(), checkIns = value();
    private final JLabel cycleNote = note("Add two cycle starts"),
            periodNote = note("Add a period end date"),
            logNote = note(" ");
    private final JLabel status = note("Loading…");
    private final JTable recent = Ui.table();
    private final JButton viewLogs = new JButton("Open daily logs"),
            viewCycles = new JButton("Track cycles"),
            viewPredictions = new JButton("View predictions");

    // Create the controls and arrange them on screen.
    public HomeView() {
        super(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(26, 28, 24, 28));
        JPanel header = new JPanel(new BorderLayout(0, 6));
        header.setOpaque(false);
        JLabel title = Ui.heading("Dashboard");
        title.setFont(Typography.bold(32));
        header.add(title, BorderLayout.CENTER);
        header.add(note("Your cycle, at a glance."), BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        JPanel metrics = new JPanel(new GridLayout(1, 3, 14, 0));
        metrics.setOpaque(false);
        metrics.add(metric("Cycle length", cycleAverage, cycleNote));
        metrics.add(metric("Period length", periodAverage, periodNote));
        metrics.add(metric("Daily check-ins", checkIns, logNote));
        JPanel overview = new JPanel(new BorderLayout(0, 10));
        overview.setOpaque(false);
        overview.add(metrics, BorderLayout.NORTH);
        GlassPanel shortcuts = new GlassPanel(new BorderLayout(0, 6), 20);
        shortcuts.setBorder(BorderFactory.createEmptyBorder(10, 16, 12, 16));
        shortcuts.add(
                note("Start with a daily check-in, or update your cycle history."),
                BorderLayout.NORTH);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        viewLogs.putClientProperty("primary", true);
        viewLogs.setToolTipText("Open Daily Logs to record flow, mood and pain");
        viewCycles.setToolTipText("Open Cycles to add a period start or end date");
        viewPredictions.setToolTipText(
                "Open Cycle Predictions to generate or view saved estimates");
        actions.add(viewLogs);
        actions.add(viewCycles);
        actions.add(viewPredictions);
        shortcuts.add(actions, BorderLayout.CENTER);
        overview.add(shortcuts, BorderLayout.SOUTH);
        body.add(overview, BorderLayout.NORTH);
        JPanel history = new JPanel(new BorderLayout(0, 8));
        history.setOpaque(false);
        JPanel section = new JPanel(new BorderLayout(12, 0));
        section.setOpaque(false);
        JPanel copy = new JPanel(new BorderLayout(0, 5));
        copy.setOpaque(false);
        JLabel heading = new JLabel("Recent check-ins");
        heading.setFont(Typography.font(Font.BOLD, 19));
        copy.add(heading, BorderLayout.NORTH);
        copy.add(note("Your five latest daily logs"), BorderLayout.SOUTH);
        section.add(copy, BorderLayout.CENTER);
        history.add(section, BorderLayout.NORTH);
        GlassPanel tableSurface = new GlassPanel(new BorderLayout());
        tableSurface.setBorder(BorderFactory.createEmptyBorder(8, 8, 12, 8));
        tableSurface.add(new JScrollPane(recent), BorderLayout.CENTER);
        history.add(tableSurface, BorderLayout.CENTER);
        history.add(status, BorderLayout.SOUTH);
        body.add(history, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
        Ui.rows(recent, new String[] {"Date", "Flow", "Mood", "Pain / 10"}, List.of());
        Ui.polish(this);
    }

    private static JLabel value() {
        JLabel label = new JLabel("—");
        label.setFont(Typography.font(Font.BOLD, 26));
        label.setForeground(Ui.INK);
        return label;
    }

    private static JLabel note(String text) {
        return Ui.hint(text);
    }

    private static JPanel metric(String title, JLabel value, JLabel caption) {
        GlassPanel card = new GlassPanel(new BorderLayout(0, 6), 18);
        card.setBorder(BorderFactory.createEmptyBorder(10, 16, 14, 16));
        card.add(note(title), BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        card.add(caption, BorderLayout.SOUTH);
        return card;
    }

    // Update the screen using data supplied by the controller; this method does not query MySQL.
    public void display(User user, List<DailyLog> logs) {
        if (user.avgCycleLength() == null) {
            cycleAverage.setText("—");
            cycleNote.setText("Add two cycle starts");
        } else {
            cycleAverage.setText(Ui.display(user.avgCycleLength()) + " days");
            cycleNote.setText("Average between starts");
        }
        if (user.avgPeriodLength() == null) {
            periodAverage.setText("—");
            periodNote.setText("Add a period end date");
        } else {
            periodAverage.setText(Ui.display(user.avgPeriodLength()) + " days");
            periodNote.setText("Average bleeding duration");
        }
        checkIns.setText(Integer.toString(logs.size()));
        if (logs.isEmpty()) {
            logNote.setText("Your first check-in awaits");
        } else {
            logNote.setText("Saved daily logs");
        }
        // Sort a copy for display so the input list is untouched; the recent table shows at most
        // five logs.
        List<DailyLog> sorted = new ArrayList<>(logs);
        sorted.sort(
                new Comparator<DailyLog>() {
                    @Override
                    public int compare(DailyLog first, DailyLog second) {
                        return second.date().compareTo(first.date());
                    }
                });
        List<Object[]> rows = new ArrayList<>();
        for (DailyLog log : sorted) {
            if (rows.size() == 5) {
                break;
            }
            rows.add(new Object[] {log.date(), log.flow(), log.mood(), log.pain()});
        }
        Ui.rows(recent, new String[] {"Date", "Flow", "Mood", "Pain / 10"}, rows);
        recent.getColumnModel().getColumn(0).setPreferredWidth(145);
        if (logs.isEmpty()) {
            status.setText("No check-ins yet. Open daily logs to add your first.");
        } else {
            status.setText(" ");
        }
    }

    // Disable actions during a background operation so repeated clicks do not start duplicate work.
    public void busy(boolean busy) {
        viewLogs.setEnabled(!busy);
        viewCycles.setEnabled(!busy);
        viewPredictions.setEnabled(!busy);
        if (busy) status.setText("Loading…");
    }

    // Register controller actions here; the view forwards clicks without doing database work.
    public void onViewLogs(Runnable action) {
        viewLogs.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        action.run();
                    }
                });
    }

    public void onViewCycles(Runnable action) {
        viewCycles.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        action.run();
                    }
                });
    }

    public void onViewPredictions(Runnable action) {
        viewPredictions.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        action.run();
                    }
                });
    }
}
