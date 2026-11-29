package controller;

import model.entity.*;
import model.service.UserService;

import view.*;

import java.time.Clock;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/**
 * UserController.java
 *
 * Coordinates account filters, details, add/edit dialogs and deletion confirmations. It calls
 * UserService in the background and updates UserView with the returned results.
 */
public final class UserController {
    private final MainFrame frame;
    private final UserView view;
    private final UserService service;
    private final Session session;
    private final Clock clock;
    private final Runnable logout;

    // Keep the view and services this controller will use.
    public UserController(
            MainFrame frame,
            UserView view,
            UserService service,
            Session session,
            Clock clock,
            Runnable logout) {
        this.frame = frame;
        this.view = view;
        this.service = service;
        this.session = session;
        this.clock = clock;
        this.logout = logout;

        view.onRefresh(
                new Runnable() {
                    @Override
                    public void run() {
                        refresh();
                    }
                });
        view.onApply(
                new Runnable() {
                    @Override
                    public void run() {
                        refresh();
                    }
                });
        view.onClear(
                new Runnable() {
                    @Override
                    public void run() {
                        view.clearFilter();
                        refresh();
                    }
                });
        view.onAdd(
                new Runnable() {
                    @Override
                    public void run() {
                        edit(null);
                    }
                });
        view.onUpdate(
                new Runnable() {
                    @Override
                    public void run() {
                        int id = view.selectedId();
                        Tasks.run(
                                frame,
                                new Consumer<Boolean>() {
                                    @Override
                                    public void accept(Boolean busy) {
                                        view.busy(busy);
                                    }
                                },
                                new Callable<User>() {
                                    @Override
                                    public User call() {
                                        // Runs in the background: ask the service for data or
                                        // perform the requested change.
                                        return service.find(id);
                                    }
                                },
                                new Consumer<User>() {
                                    @Override
                                    public void accept(User value) {
                                        edit(value);
                                    }
                                });
                    }
                });
        view.onDelete(
                new Runnable() {
                    @Override
                    public void run() {
                        delete();
                    }
                });
        view.onView(
                new Runnable() {
                    @Override
                    public void run() {
                        details(view.selectedId());
                    }
                });
        view.onById(
                new Runnable() {
                    @Override
                    public void run() {
                        Tasks.lookup(
                                frame,
                                new IntConsumer() {
                                    @Override
                                    public void accept(int value) {
                                        details(value);
                                    }
                                });
                    }
                });
    }

    private record Loaded(List<User> all, List<User> rows) {}

    // Capture the selected filters, load data in the background, then refresh this screen.
    public void refresh() {
        Integer owner = view.owner(), year = view.year(), month = view.month();
        Tasks.run(
                frame,
                new Consumer<Boolean>() {
                    @Override
                    public void accept(Boolean busy) {
                        view.busy(busy);
                    }
                },
                new Callable<Loaded>() {
                    @Override
                    public Loaded call() {
                        // Runs in the background: ask the service for data or perform the requested
                        // change.
                        List<User> all = service.list(null, null, null);
                        if (owner == null && year == null && month == null) {
                            return new Loaded(all, all);
                        } else {
                            return new Loaded(all, service.list(owner, year, month));
                        }
                    }
                },
                new Consumer<Loaded>() {
                    @Override
                    public void accept(Loaded data) {
                        view.users(data.all());
                        Set<Integer> years = new TreeSet<>();
                        years.add(LocalDate.now(clock).getYear());
                        for (User user : data.all()) {
                            years.add(user.createdAt().getYear());
                        }
                        view.years(years);
                        view.display(data.rows());
                    }
                });
    }

    // Load the selected record through its service and show the returned values in a detail dialog.
    private void details(int id) {
        Tasks.run(
                frame,
                new Consumer<Boolean>() {
                    @Override
                    public void accept(Boolean busy) {
                        view.busy(busy);
                    }
                },
                new Callable<User>() {
                    @Override
                    public User call() {
                        // Runs in the background: ask the service for data or perform the requested
                        // change.
                        return service.find(id);
                    }
                },
                new Consumer<User>() {
                    @Override
                    public void accept(User u) {
                        Ui.details(
                                frame,
                                "User details",
                                "ID: "
                                        + u.id()
                                        + "\nName: "
                                        + u.name()
                                        + "\nEmail: "
                                        + u.email()
                                        + "\nRole: "
                                        + u.role()
                                        + "\nRegistered: "
                                        + Ui.display(u.createdAt())
                                        + "\nAverage cycle days: "
                                        + Ui.display(u.avgCycleLength())
                                        + "\nAverage period days: "
                                        + Ui.display(u.avgPeriodLength()));
                    }
                });
    }

    // Prepare the add/edit dialog and connect Save to the appropriate service call.
    private void edit(User user) {
        UserFormDialog dialog = new UserFormDialog(frame, user, session.admin(), false);
        dialog.onSave(
                new Runnable() {
                    @Override
                    public void run() {
                        String name = dialog.nameInput(),
                                email = dialog.email(),
                                role = dialog.role();
                        char[] password = dialog.password(), current = dialog.currentPassword();
                        Tasks.run(
                                dialog,
                                new Consumer<Boolean>() {
                                    @Override
                                    public void accept(Boolean busy) {
                                        dialog.busy(busy);
                                    }
                                },
                                new Callable<Integer>() {
                                    @Override
                                    public Integer call() {
                                        // Runs in the background: ask the service for data or
                                        // perform the requested change.
                                        if (user == null)
                                            return service.add(name, email, password, role);
                                        service.update(
                                                user.id(), name, email, role, password, current);
                                        return user.id();
                                    }
                                },
                                new Consumer<Integer>() {
                                    @Override
                                    public void accept(Integer id) {
                                        dialog.dispose();
                                        if (user != null
                                                && id == session.userId()
                                                && !role.equals(session.role())) logout.run();
                                        else refresh();
                                    }
                                });
                    }
                });
        dialog.setVisible(true);
    }

    // Get confirmation before asking the service to delete the selected record.
    private void delete() {
        int id = view.selectedId();
        Tasks.run(
                frame,
                new Consumer<Boolean>() {
                    @Override
                    public void accept(Boolean busy) {
                        view.busy(busy);
                    }
                },
                new Callable<int[]>() {
                    @Override
                    public int[] call() {
                        return service.affected(id);
                    }
                },
                new Consumer<int[]>() {
                    @Override
                    public void accept(int[] counts) {
                        if (!Ui.confirm(
                                frame,
                                "Delete user #"
                                        + id
                                        + "? This also deletes "
                                        + counts[0]
                                        + " cycles, "
                                        + counts[1]
                                        + " daily logs, "
                                        + counts[2]
                                        + " symptoms, and "
                                        + counts[3]
                                        + " predictions.")) return;
                        Tasks.run(
                                frame,
                                new Consumer<Boolean>() {
                                    @Override
                                    public void accept(Boolean busy) {
                                        view.busy(busy);
                                    }
                                },
                                new Callable<Integer>() {
                                    @Override
                                    public Integer call() {
                                        // Runs in the background: ask the service for data or
                                        // perform the requested change.
                                        service.delete(id);
                                        return id;
                                    }
                                },
                                new Consumer<Integer>() {
                                    @Override
                                    public void accept(Integer removed) {
                                        if (removed == session.userId()) logout.run();
                                        else refresh();
                                    }
                                });
                    }
                });
    }
}
