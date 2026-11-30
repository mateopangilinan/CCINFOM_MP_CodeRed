package view;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

/**
 * RecordActions.java
 *
 * Provides the record table and shared add, edit, details, delete, ID-lookup and refresh
 * buttons. It manages selection and loading-state feedback and forwards events to each screen's
 * controller.
 */
final class RecordActions extends JPanel {
    private final JTable table = Ui.table();
    private final JLabel status = new JLabel(" ");
    private final JButton add = new JButton("Add new"),
            update = new JButton("Edit"),
            delete = new JButton("Delete"),
            view = new JButton("Details"),
            byId = new JButton("Find by ID"),
            refresh = new JButton("Refresh");
    private boolean busy;

    // Create the controls and arrange them on screen.
    RecordActions(String[] columns) {
        this(columns, "Add new");
    }

    // Create the controls and arrange them on screen; listeners only notify the controller.
    RecordActions(String[] columns, String addText) {
        super(new BorderLayout(0, 8));
        add.setText(addText);
        setOpaque(false);
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        add.putClientProperty("primary", true);
        for (JButton b : new JButton[] {add, update, view, delete, byId, refresh}) toolbar.add(b);
        add.setToolTipText("Create a record");
        update.setToolTipText("Edit the selected row");
        view.setToolTipText("Read all details of the selected row");
        delete.setToolTipText("Delete the selected row after confirmation");
        byId.setToolTipText("Look up a record using its numeric ID");
        refresh.setToolTipText("Reload records and filter options");
        add(toolbar, BorderLayout.NORTH);
        GlassPanel surface = new GlassPanel(new BorderLayout());
        surface.setBorder(BorderFactory.createEmptyBorder(10, 8, 14, 8));
        surface.add(new JScrollPane(table), BorderLayout.CENTER);
        add(surface, BorderLayout.CENTER);
        status.setFont(Typography.font(Font.PLAIN, 12));
        status.setForeground(Ui.MUTED);
        add(status, BorderLayout.SOUTH);
        Ui.polish(this);
        Ui.rows(table, columns, List.of());
        table.getSelectionModel()
                .addListSelectionListener(
                        new ListSelectionListener() {
                            @Override
                            public void valueChanged(ListSelectionEvent e) {
                                selection();
                            }
                        });
        table.addMouseListener(
                new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseClicked(java.awt.event.MouseEvent e) {
                        if (e.getClickCount() == 2
                                && SwingUtilities.isLeftMouseButton(e)
                                && table.rowAtPoint(e.getPoint()) >= 0) view.doClick();
                    }
                });
        table.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "details");
        table.getActionMap()
                .put(
                        "details",
                        new AbstractAction() {
                            @Override
                            public void actionPerformed(ActionEvent e) {
                                view.doClick();
                            }
                        });
        selection();
    }

    private String countText() {
        int count = table.getRowCount();
        if (count == 1) {
            return "1 record";
        } else {
            return count + " records";
        }
    }

    // Enable row actions for a selected record and update the helper text when the selection
    // changes.
    private void selection() {
        boolean selected = table.getSelectedRow() >= 0 && !busy;
        update.setEnabled(selected);
        delete.setEnabled(selected);
        view.setEnabled(selected);
        if (!busy) {
            if (table.getRowCount() == 0) {
                status.setText(
                        "No records to show. Choose " + add.getText() + " or reset the filters.");
            } else if (selected) {
                status.setText(countText() + " · Selected #" + selectedId());
            } else {
                status.setText(countText() + " · Select a row for details or editing.");
            }
        }
    }

    // Return the ID of the selected record, accounting for any table sorting.
    int selectedId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return -1;
        } else {
            return ((Number) table.getModel().getValueAt(table.convertRowIndexToModel(row), 0))
                    .intValue();
        }
    }

    // Update the screen using data supplied by the controller; this method does not query MySQL.
    void display(String[] columns, List<Object[]> rows) {
        Ui.rows(table, columns, rows);
        selection();
    }

    // Disable actions during a background operation so repeated clicks do not start duplicate work.
    void busy(boolean b) {
        busy = b;
        for (JButton x : new JButton[] {add, byId, refresh}) x.setEnabled(!b);
        table.setEnabled(!b);
        if (b) {
            status.setText("Working…");
        }
        selection();
    }

    // Register controller actions here; the view forwards clicks without doing database work.
    void onAdd(Runnable r) {
        add.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        r.run();
                    }
                });
    }

    void onUpdate(Runnable r) {
        update.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        r.run();
                    }
                });
    }

    void onDelete(Runnable r) {
        delete.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        r.run();
                    }
                });
    }

    void onView(Runnable r) {
        view.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        r.run();
                    }
                });
    }

    void onById(Runnable r) {
        byId.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        r.run();
                    }
                });
    }

    void onRefresh(Runnable r) {
        refresh.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        r.run();
                    }
                });
    }
}
