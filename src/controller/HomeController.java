package controller;

import model.entity.*;
import model.service.*;

import view.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

/**
 * HomeController.java
 *
 * Loads the signed-in account summary and recent daily logs for the dashboard. It also connects
 * dashboard shortcuts and sidebar buttons to navigation actions supplied by App.
 */
public final class HomeController {
    private final MainFrame frame;
    private final HomeView view;
    private final UserService users;
    private final DailyLogService logs;
    private final Session session;

    // Keep the view and services this controller will use.
    public HomeController(
            MainFrame frame,
            HomeView view,
            UserService users,
            DailyLogService logs,
            Session session) {
        this.frame = frame;
        this.view = view;
        this.users = users;
        this.logs = logs;
        this.session = session;
    }

    // Connect dashboard shortcuts and sidebar clicks to the actions created in App.
    public void bindNavigation(Sidebar sidebar, Map<String, Runnable> navigation, Runnable logout) {
        for (Map.Entry<String, Runnable> entry : navigation.entrySet()) {
            sidebar.onNavigate(entry.getKey(), entry.getValue());
        }
        sidebar.onLogout(logout);
        view.onViewLogs(navigation.get("Daily Logs"));
        view.onViewCycles(navigation.get("Cycles"));
        view.onViewPredictions(navigation.get("Cycle Predictions"));
    }

    private record Overview(User user, List<DailyLog> logs) {}

    // Capture the selected filters, load data in the background, then refresh this screen.
    public void refresh() {
        Tasks.run(
                frame,
                new Consumer<Boolean>() {
                    @Override
                    public void accept(Boolean busy) {
                        view.busy(busy);
                    }
                },
                new Callable<Overview>() {
                    @Override
                    public Overview call() {
                        // Runs in the background: ask the service for data or perform the requested
                        // change.
                        return new Overview(
                                users.find(session.userId()), logs.list(session.userId(), null));
                    }
                },
                new Consumer<Overview>() {
                    @Override
                    public void accept(Overview data) {
                        view.display(data.user(), data.logs());
                    }
                });
    }
}
