package view;

import java.time.*;
import java.time.format.TextStyle;
import java.util.*;

import javax.swing.*;

/**
 * DateFilter.java
 *
 * Provides reusable month and year selectors with English month names. It returns null for empty
 * selections and preserves the selected year when available years are refreshed.
 */
final class DateFilter extends JPanel {
    private final JComboBox<String> month = new JComboBox<>();
    private final JComboBox<Integer> year = new JComboBox<>();

    // Create the controls and arrange them on screen.
    DateFilter() {
        setOpaque(false);
        year.setPrototypeDisplayValue(2026);
        year.putClientProperty("placeholder", "Year");
        // The first item is the empty choice; the remaining positions match month numbers 1 to 12.
        month.addItem("Select month");
        for (Month m : Month.values())
            month.addItem(m.getDisplayName(TextStyle.FULL, Locale.ENGLISH));
        add(month);
        add(year);
        month.setToolTipText("Choose a month and year, then apply the filter");
        year.setToolTipText("Choose a year together with the month");
        month.getAccessibleContext().setAccessibleName("Filter month");
        year.getAccessibleContext().setAccessibleName("Filter year");
    }

    Integer month() {
        if (month.getSelectedIndex() <= 0) {
            return null;
        } else {
            return month.getSelectedIndex();
        }
    }

    Integer year() {
        return (Integer) year.getSelectedItem();
    }

    // Refresh the available years while keeping the current selection where possible.
    void years(Collection<Integer> years) {
        // Remember the selected year before rebuilding the list so a refresh does not unnecessarily
        // clear it.
        Integer old = year();
        year.removeAllItems();
        year.addItem(null);
        for (Integer availableYear : new TreeSet<>(years).descendingSet()) {
            year.addItem(availableYear);
        }
        year.setSelectedItem(old);
    }

    // Reset these selectors to their initial empty choices.
    void clear() {
        month.setSelectedIndex(0);
        year.setSelectedItem(null);
    }

    // Disable actions during a background operation so repeated clicks do not start duplicate work.
    void busy(boolean busy) {
        month.setEnabled(!busy);
        year.setEnabled(!busy);
    }
}
