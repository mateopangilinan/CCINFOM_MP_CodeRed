import config.Database;

import controller.*;

import model.dao.*;
import model.entity.Session;
import model.service.*;

import view.*;

import java.time.*;
import java.util.*;
import java.util.function.Consumer;

import javax.swing.*;

/**
 * App.java
 *
 * Starts CODE RED and connects the views, controllers, services and DAOs. It opens the login
 * screen and builds a new set of screens for each signed-in session.
 */
public final class App {
    private final Database db;
    private final Clock clock;
    private final AuthService auth;
    private final MainFrame frame;
    private final UserDao users = new UserDao();
    private final CycleDao cycles = new CycleDao();
    private final DailyLogDao logs = new DailyLogDao();
    private final SymptomDao symptoms = new SymptomDao();
    private final PredictionDao predictions = new PredictionDao();
    private final ReportDao reports = new ReportDao();

    App(Database db, Clock clock, AuthService auth, MainFrame frame) {
        this.db = db;
        this.clock = clock;
        this.auth = auth;
        this.frame = frame;
    }

    // Build a fresh login screen so listeners and data from an old session are discarded.
    void login() {
        // Discard old screens and their listeners before creating the next session's UI.
        frame.clearScreens();
        LoginView view = new LoginView();
        new LoginController(
                frame,
                view,
                auth,
                new Consumer<Session>() {
                    @Override
                    public void accept(Session value) {
                        signedIn(value);
                    }
                });
        frame.addScreen("Login", view);
        frame.showScreen("Login");
    }

    // Create the services for this session, then connect the eight screens and sidebar actions.
    private void signedIn(Session session) {
        // Discard old screens and their listeners before creating the next session's UI.
        frame.clearScreens();
        // Each service receives this signed-in session so all later requests can check its
        // permissions.
        UserService userService = new UserService(db, users, session, clock);
        CycleService cycleService = new CycleService(db, users, cycles, session, clock);
        DailyLogService logService = new DailyLogService(db, users, logs, session, clock);
        SymptomService symptomService = new SymptomService(db, users, logs, symptoms, session);
        PredictionService predictionService =
                new PredictionService(db, users, cycles, predictions, session, clock);
        ReportService reportService = new ReportService(db, users, reports, session, clock);
        HomeView homeView = new HomeView();
        Sidebar sidebar = new Sidebar(session.name(), session.role());
        frame.showSidebar(sidebar);
        HomeController homeController =
                new HomeController(frame, homeView, userService, logService, session);
        UserView userView = new UserView(session.admin());
        CycleView cycleView = new CycleView(session.admin());
        DailyLogView logView = new DailyLogView(session.admin());
        SymptomView symptomView = new SymptomView(session.admin());
        PredictionView predictionView = new PredictionView(session.admin());
        ReportView reportView = new ReportView(session.admin(), LocalDate.now(clock));
        UserController userController =
                new UserController(
                        frame,
                        userView,
                        userService,
                        session,
                        clock,
                        new Runnable() {
                            @Override
                            public void run() {
                                login();
                            }
                        });
        CycleController cycleController =
                new CycleController(frame, cycleView, cycleService, userService, clock);
        DailyLogController logController =
                new DailyLogController(frame, logView, logService, userService);
        SymptomController symptomController =
                new SymptomController(frame, symptomView, symptomService, logService, userService);
        PredictionController predictionController =
                new PredictionController(frame, predictionView, predictionService, userService);
        ReportController reportController =
                new ReportController(
                        frame,
                        reportView,
                        reportService,
                        userService,
                        cycleService,
                        logService,
                        predictionService);
        frame.addScreen("Home", homeView);
        frame.addScreen("Users", userView);
        frame.addScreen("Cycles", cycleView);
        frame.addScreen("Daily Logs", logView);
        frame.addScreen("Symptoms", symptomView);
        frame.addScreen("Cycle Predictions", predictionView);
        frame.addScreen("Reports", reportView);
        // Each navigation callback shows one existing screen and reloads its authorized data.
        // Each navigation action shows its screen and asks that screen's controller to refresh its
        // data.
        Map<String, Runnable> navigation = new LinkedHashMap<>();
        navigation.put(
                "Home",
                new Runnable() {
                    @Override
                    public void run() {
                        frame.showScreen("Home");
                        homeController.refresh();
                    }
                });
        navigation.put(
                "Users",
                new Runnable() {
                    @Override
                    public void run() {
                        frame.showScreen("Users");
                        userController.refresh();
                    }
                });
        navigation.put(
                "Cycles",
                new Runnable() {
                    @Override
                    public void run() {
                        frame.showScreen("Cycles");
                        cycleController.refresh();
                    }
                });
        navigation.put(
                "Daily Logs",
                new Runnable() {
                    @Override
                    public void run() {
                        frame.showScreen("Daily Logs");
                        logController.refresh();
                    }
                });
        navigation.put(
                "Symptoms",
                new Runnable() {
                    @Override
                    public void run() {
                        frame.showScreen("Symptoms");
                        symptomController.refresh();
                    }
                });
        navigation.put(
                "Cycle Predictions",
                new Runnable() {
                    @Override
                    public void run() {
                        frame.showScreen("Cycle Predictions");
                        predictionController.refresh();
                    }
                });
        navigation.put(
                "Reports",
                new Runnable() {
                    @Override
                    public void run() {
                        frame.showScreen("Reports");
                        reportController.refresh();
                    }
                });
        homeController.bindNavigation(
                sidebar,
                navigation,
                new Runnable() {
                    @Override
                    public void run() {
                        login();
                    }
                });
        frame.showScreen("Home");
        homeController.refresh();
    }

    // Load configuration first, then create the Swing window on its event thread.
    public static void main(String[] args) {
        Database db;
        try {
            db = Database.load();
        } catch (exception.AppException e) {
            SwingUtilities.invokeLater(
                    new Runnable() {
                        @Override
                        public void run() {
                            GlassTheme.install();
                            Ui.error(null, e.getMessage());
                        }
                    });
            return;
        }
        Clock clock = Clock.system(ZoneId.of("Asia/Manila"));
        // Initialize password work off the EDT; startup never imports or resets a database.
        AuthService auth = new AuthService(db, new UserDao(), clock);
        SwingUtilities.invokeLater(
                new Runnable() {
                    @Override
                    public void run() {
                        MainFrame frame = new MainFrame();
                        App app = new App(db, clock, auth, frame);
                        app.login();
                        frame.setVisible(true);
                    }
                });
    }
}
