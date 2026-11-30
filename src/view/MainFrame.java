package view;

import java.awt.*;
import java.util.List;

import javax.swing.*;

/**
 * MainFrame.java
 *
 * Provides the main application window, sidebar area and CardLayout screen container. It
 * switches the visible screen, tracks loading state and clears screens when sessions change.
 */
public final class MainFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel screens = new JPanel(cards);
    private final JPanel backdrop = new GlassBackground(new BorderLayout());
    private Sidebar sidebar;
    private int activeWork;

    // Create the controls and arrange them on screen.
    public MainFrame() {
        super("CODE RED | Period Tracker");
        GlassTheme.install();
        screens.setOpaque(false);
        backdrop.add(screens, BorderLayout.CENTER);
        setContentPane(backdrop);
        setIconImages(
                List.of(BrandAssets.image(32), BrandAssets.image(64), BrandAssets.image(128)));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 760);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);
    }

    // Register a screen under the name used for navigation.
    public void addScreen(String name, JPanel view) {
        screens.add(view, name);
    }

    // Show the selected card and update the highlighted sidebar item.
    public void showScreen(String name) {
        cards.show(screens, name);
        if (sidebar != null) sidebar.select(name);
    }

    // Attach navigation after login, replacing any sidebar left from a previous session.
    public void showSidebar(Sidebar sidebar) {
        this.sidebar = sidebar;
        backdrop.add(sidebar, BorderLayout.WEST);
        backdrop.revalidate();
        backdrop.repaint();
    }

    // Disable navigation while a screen operation is still running.
    public void beginWork() {
        activeWork++;
        if (sidebar != null) sidebar.busy(true);
    }

    // Re-enable navigation after the operation finishes.
    public void endWork() {
        activeWork = Math.max(0, activeWork - 1);
        if (sidebar != null) sidebar.busy(activeWork > 0);
    }

    // Remove the previous session's screens and sidebar before showing a new session.
    public void clearScreens() {
        if (sidebar != null) {
            backdrop.remove(sidebar);
            sidebar = null;
        }
        activeWork = 0;
        screens.removeAll();
        screens.revalidate();
        screens.repaint();
    }
}
