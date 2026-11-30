package view;

import model.entity.User;

import java.util.List;

import javax.swing.*;

/**
 * OwnerFilter.java
 *
 * Provides the reusable account filter and displays account options supplied by a controller. It
 * is a presentation control; services and scoped SQL remain responsible for ownership checks.
 */
final class OwnerFilter extends JComboBox<Object> {
    private final boolean all;

    // Create the controls and arrange them on screen.
    OwnerFilter(boolean all) {
        this.all = all;
        setPrototypeDisplayValue("Select user name (#1234)");
        if (all) {
            setToolTipText("Show all accounts or choose one account");
        } else {
            setToolTipText("Showing your own records");
        }
        getAccessibleContext().setAccessibleName("Account filter");
    }

    // Fill the account choices with the records supplied by the controller.
    void users(List<User> users) {
        Integer selected = owner();
        removeAllItems();
        if (all) addItem("All authorized users");
        for (User u : users) addItem(u);
        if (selected != null)
            for (int i = 0; i < getItemCount(); i++)
                if (getItemAt(i) instanceof User u && u.id() == selected) setSelectedIndex(i);
        setEnabled(all);
    }

    Integer owner() {
        if (getSelectedItem() instanceof User u) {
            return u.id();
        } else {
            return null;
        }
    }

    // Disable actions during a background operation so repeated clicks do not start duplicate work.
    void busy(boolean busy) {
        setEnabled(all && !busy);
    }

    // Reset these selectors to their initial empty choices.
    void clear() {
        if (getItemCount() > 0) setSelectedIndex(0);
    }
}
