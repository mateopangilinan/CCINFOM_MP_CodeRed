package view;

import utilities.Dates;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import javax.swing.*;
import javax.swing.table.*;
import javax.swing.text.*;

/**
 * Ui.java
 *
 * Collects shared screen colors, labels, table setup, field formatting and standard dialogs.
 * These presentation helpers keep the screens consistent and do not perform database operations.
 */
public final class Ui {
    private Ui() {}

    public static final Color RED = new Color(222, 45, 38);
    public static final Color CORAL = new Color(252, 146, 114);
    public static final Color PEACH = new Color(254, 224, 210);
    public static final Color INK = new Color(55, 45, 42);
    public static final Color MUTED = new Color(111, 91, 83);
    public static final Color FAINT = new Color(158, 138, 130);
    public static final Color BORDER = new Color(227, 204, 194);
    public static final Color SURFACE = new Color(255, 252, 250);
    public static final Color ACTION = RED;

    // Build a logo label with the shared spacing and alignment.
    public static JLabel brand() {
        return brand(32);
    }

    // Build a logo label with the shared spacing and alignment.
    public static JLabel brand(int size) {
        JLabel label = new JLabel("CODE RED", BrandAssets.icon(size), SwingConstants.CENTER);
        label.setIconTextGap(9);
        if (size > 40) {
            label.setHorizontalTextPosition(SwingConstants.CENTER);
            label.setVerticalTextPosition(SwingConstants.BOTTOM);
        }
        label.setForeground(ACTION);
        label.setFont(Typography.bold(13));
        return label;
    }

    // Create the bold heading style used across screens.
    public static JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Typography.bold(28));
        l.setForeground(INK);
        return l;
    }

    // Place a page title and any supporting text into the same header layout.
    public static JPanel header(String title) {
        return header(title, null);
    }

    // Place a page title and any supporting text into the same header layout.
    public static JPanel header(String title, String description) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        JPanel copy = new JPanel(new BorderLayout(0, 5));
        copy.setOpaque(false);
        copy.add(heading(title), BorderLayout.NORTH);
        if (description != null) copy.add(hint(description), BorderLayout.SOUTH);
        p.add(copy, BorderLayout.CENTER);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        return p;
    }

    // Use the smaller secondary text style for helpful labels.
    public static JLabel hint(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Typography.font(Font.PLAIN, 12));
        label.setForeground(MUTED);
        return label;
    }

    // Place filter fields and their action buttons on a shared glass surface.
    static GlassPanel filters(JPanel fields, JPanel actions) {
        GlassPanel surface = new GlassPanel(new GridLayout(0, 1, 0, 3));
        surface.setBorder(BorderFactory.createEmptyBorder(8, 12, 10, 12));
        surface.add(fields);
        surface.add(actions);
        return surface;
    }

    /** Only presentation defaults; this never discovers forms or wires record operations. */
    public static void polish(Component component) {
        if (component instanceof JPanel p && !(p instanceof GlassBackground)) p.setOpaque(false);
        if (component instanceof JScrollPane p) {
            p.setOpaque(false);
            p.getViewport().setOpaque(false);
            p.setBorder(BorderFactory.createEmptyBorder());
            if (p.getViewport().getView() instanceof JTable table)
                p.setColumnHeaderView(table.getTableHeader());
            if (p.getColumnHeader() != null) p.getColumnHeader().setOpaque(false);
            p.getHorizontalScrollBar().setOpaque(false);
            p.getVerticalScrollBar().setOpaque(false);
        }
        if (component instanceof JLabel label && !(label.getParent() instanceof JTable)) {
            if (label.getForeground() instanceof javax.swing.plaf.UIResource)
                label.setForeground(INK);
        }
        if (component instanceof Container container)
            for (Component child : container.getComponents()) polish(child);
    }

    // Show an error message inside a consistently styled dialog.
    public static void error(Component parent, String text) {
        option(
                parent,
                text,
                "CODE RED — Please check",
                JOptionPane.ERROR_MESSAGE,
                JOptionPane.DEFAULT_OPTION,
                false);
    }

    // Show a confirmation or information message without changing saved data.
    public static void info(Component parent, String text) {
        option(
                parent,
                text,
                "CODE RED",
                JOptionPane.INFORMATION_MESSAGE,
                JOptionPane.DEFAULT_OPTION,
                false);
    }

    // Return true only when the person explicitly confirms the action.
    public static boolean confirm(Component parent, String text) {
        Object value =
                option(
                        parent,
                        text,
                        "Confirm",
                        JOptionPane.WARNING_MESSAGE,
                        JOptionPane.YES_NO_OPTION,
                        false);
        return value instanceof Integer n && n == JOptionPane.YES_OPTION;
    }

    // Ask for a record ID; cancel returns null instead of starting a lookup.
    public static String id(Component parent) {
        Object value =
                option(
                        parent,
                        "Record ID:",
                        "Find by ID",
                        JOptionPane.QUESTION_MESSAGE,
                        JOptionPane.OK_CANCEL_OPTION,
                        true);
        if (value == null) {
            return null;
        } else {
            return value.toString();
        }
    }

    public static void showComponentDialog(Component parent, Component message, String title) {
        option(
                parent,
                message,
                title,
                JOptionPane.PLAIN_MESSAGE,
                JOptionPane.DEFAULT_OPTION,
                false);
    }

    // Build the shared option dialog and return the selected choice.
    private static Object option(
            Component parent, Object message, String title, int type, int buttons, boolean input) {
        JOptionPane pane = new JOptionPane(message, type, buttons);
        pane.setWantsInput(input);
        JDialog dialog = pane.createDialog(parent, title);
        GlassBackground background = new GlassBackground(new BorderLayout());
        background.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        GlassPanel surface = new GlassPanel(new BorderLayout());
        surface.add(pane, BorderLayout.CENTER);
        background.add(surface, BorderLayout.CENTER);
        polish(background);
        dialog.setContentPane(background);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        Object selected = pane.getValue();
        Object value = selected;
        if (input) {
            value = pane.getInputValue();
        }
        dialog.dispose();
        if (input
                && (!(selected instanceof Integer n)
                        || n != JOptionPane.OK_OPTION
                        || value == JOptionPane.UNINITIALIZED_VALUE)) return null;
        return value;
    }

    // Create a read-only record table with consistent selection and date sorting.
    public static JTable table() {
        JTable table =
                new JTable() {
                    @Override
                    public boolean getScrollableTracksViewportWidth() {
                        return getParent() != null
                                && getPreferredSize().width < getParent().getWidth();
                    }
                };
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(42);
        table.setFont(Typography.font(Font.PLAIN, 13));
        table.setForeground(INK);
        table.setOpaque(false);
        table.setFillsViewportHeight(true);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(PEACH);
        table.setSelectionForeground(INK);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setToolTipText("Double-click a row for details. Click a column heading to sort.");
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.getTableHeader().setReorderingAllowed(false);
        DefaultTableCellRenderer renderer =
                new DefaultTableCellRenderer() {
                    @Override
                    public Component getTableCellRendererComponent(
                            JTable t,
                            Object value,
                            boolean selected,
                            boolean focus,
                            int row,
                            int column) {
                        super.getTableCellRendererComponent(t, value, selected, focus, row, column);
                        setBorder(BorderFactory.createEmptyBorder(0, 13, 0, 13));
                        setOpaque(false);
                        if (selected) {
                            setBackground(t.getSelectionBackground());
                        } else if (row % 2 == 0) {
                            setBackground(new Color(255, 255, 255, 65));
                        } else {
                            setBackground(new Color(255, 255, 255, 15));
                        }
                        if (value == null) {
                            setForeground(MUTED);
                        } else {
                            setForeground(INK);
                        }
                        return this;
                    }

                    @Override
                    protected void paintComponent(Graphics g) {
                        g.setColor(getBackground());
                        g.fillRect(0, 0, getWidth(), getHeight());
                        super.paintComponent(g);
                    }

                    @Override
                    protected void setValue(Object value) {
                        super.setValue(display(value));
                    }
                };
        table.setDefaultRenderer(Object.class, renderer);
        table.setDefaultRenderer(Number.class, renderer);
        table.setDefaultRenderer(java.util.Date.class, renderer);
        table.getTableHeader().setOpaque(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 42));
        table.getTableHeader()
                .setDefaultRenderer(
                        new DefaultTableCellRenderer() {
                            @Override
                            public Component getTableCellRendererComponent(
                                    JTable t,
                                    Object value,
                                    boolean selected,
                                    boolean focus,
                                    int row,
                                    int column) {
                                super.getTableCellRendererComponent(
                                        t, value, selected, focus, row, column);
                                setOpaque(false);
                                setForeground(MUTED);
                                setFont(Typography.font(Font.BOLD, 11));
                                setBorder(
                                        BorderFactory.createCompoundBorder(
                                                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                                                BorderFactory.createEmptyBorder(0, 13, 0, 13)));
                                return this;
                            }
                        });
        return table;
    }

    // Format dates as words and missing values as a dash for display.
    public static String display(Object value) {
        if (value == null) {
            return "—";
        } else if (value instanceof BigDecimal n) {
            return n.setScale(1, java.math.RoundingMode.HALF_UP).toPlainString();
        } else if (value instanceof LocalDate date) {
            return Dates.input(date);
        } else if (value instanceof java.sql.Date date) {
            return Dates.input(date.toLocalDate());
        } else {
            return value.toString();
        }
    }

    // Restrict typed and pasted text so it fits the field's maximum length.
    static void limit(JTextComponent field, int maximum) {
        ((AbstractDocument) field.getDocument())
                .setDocumentFilter(
                        new DocumentFilter() {
                            @Override
                            public void insertString(
                                    FilterBypass fb, int offset, String text, AttributeSet attrs)
                                    throws BadLocationException {
                                replace(fb, offset, 0, text, attrs);
                            }

                            @Override
                            public void replace(
                                    FilterBypass fb,
                                    int offset,
                                    int length,
                                    String text,
                                    AttributeSet attrs)
                                    throws BadLocationException {
                                String old =
                                        fb.getDocument().getText(0, fb.getDocument().getLength());
                                if (text == null) {
                                    text = "";
                                }
                                String next =
                                        old.substring(0, offset)
                                                + text
                                                + old.substring(offset + length);
                                if (next.codePointCount(0, next.length()) <= maximum)
                                    fb.replace(offset, length, text, attrs);
                                else Toolkit.getDefaultToolkit().beep();
                            }
                        });
    }

    // Replace the displayed rows and keep the column types needed for correct sorting.
    public static void rows(JTable table, String[] columns, List<Object[]> rows) {
        DefaultTableModel model =
                new DefaultTableModel(columns, 0) {
                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return false;
                    }

                    @Override
                    public Class<?> getColumnClass(int col) {
                        for (Object[] row : rows) if (row[col] != null) return row[col].getClass();
                        return Object.class;
                    }
                };
        for (Object[] row : rows) model.addRow(row);
        table.setModel(model);
        for (int i = 0; i < columns.length; i++)
            table.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(
                            switch (columns[i]) {
                                case "ID" -> 52;
                                case "User ID", "Log ID", "± days" -> 70;
                                case "Pain / 10" -> 90;
                                case "Registered",
                                        "Date",
                                        "Start",
                                        "Period end",
                                        "Prediction date",
                                        "Estimate start",
                                        "Estimate end" ->
                                        210;
                                case "Cycle length", "Flow", "Mood", "Severity / 5" -> 105;
                                case "Notes" -> 200;
                                default -> 160;
                            });
    }

    // Show read-only record details in a dialog.
    public static void details(Component parent, String title, String text) {
        JTextArea area = new JTextArea(text, 16, 52);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setCaretPosition(0);
        area.setFont(Typography.font(Font.PLAIN, 14));
        area.setOpaque(false);
        area.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        showComponentDialog(parent, new JScrollPane(area), title);
    }

    // Add a label and its input together and connect them for keyboard accessibility.
    static void field(JPanel panel, String label, JComponent input) {

        JLabel l = new JLabel(label);
        l.setLabelFor(input);

        if (label.equals("Account *"))
            input.setToolTipText("The account cannot be changed after saving");
        panel.add(l);
        panel.add(input);
    }

    // Add the shared form heading, save/cancel controls and dialog sizing.
    static void finish(JDialog dialog, JPanel fields, JButton save, Runnable close) {
        GlassBackground root = new GlassBackground(new BorderLayout(0, 14));
        root.setBorder(BorderFactory.createEmptyBorder(24, 26, 24, 26));
        root.add(header(dialog.getTitle()), BorderLayout.NORTH);
        GlassPanel surface = new GlassPanel(new BorderLayout());
        surface.add(fields, BorderLayout.CENTER);
        root.add(surface, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JPanel footer = new JPanel(new BorderLayout());
        footer.add(hint("* Required · Dates: September 29, 2026"), BorderLayout.WEST);
        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        close.run();
                    }
                });
        buttons.add(cancel);
        buttons.add(save);
        footer.add(buttons, BorderLayout.EAST);
        root.add(footer, BorderLayout.SOUTH);
        polish(root);
        dialog.setContentPane(root);
        dialog.getRootPane().setDefaultButton(save);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(680, dialog.getHeight()));
        dialog.setSize(Math.max(680, dialog.getWidth()), dialog.getHeight());
        dialog.setLocationRelativeTo(dialog.getOwner());
    }
}
