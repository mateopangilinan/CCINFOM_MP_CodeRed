package controller;

import model.entity.*;
import model.service.*;

import utilities.Validation;

import view.*;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/**
 * DailyLogController.java
 *
 * Coordinates the daily-log screen and its forms, filters and confirmations. It calls
 * DailyLogService in the background and updates the view when operations finish.
 */
public final class DailyLogController {
    private final MainFrame frame;
    private final DailyLogView view;
    private final DailyLogService service;
    private final UserService users;

    // Keep the view and services this controller will use.
    public DailyLogController(
            MainFrame frame, DailyLogView view, DailyLogService service, UserService users) {
        this.frame = frame;
        this.view = view;
        this.service = service;
        this.users = users;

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
                                new Callable<DailyLog>() {
                                    @Override
                                    public DailyLog call() {
                                        // Runs in the background: ask the service for data or
                                        // perform the requested change.
                                        return service.find(id);
                                    }
                                },
                                new Consumer<DailyLog>() {
                                    @Override
                                    public void accept(DailyLog value) {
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

    private record Loaded(List<User> users, List<DailyLog> rows) {}

    // Capture the selected filters, load data in the background, then refresh this screen.
    public void refresh() {
        Integer owner = view.owner();
        String flow = view.filter();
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
                        return new Loaded(users.list(null, null, null), service.list(owner, flow));
                    }
                },
                new Consumer<Loaded>() {
                    @Override
                    public void accept(Loaded d) {
                        view.users(d.users());
                        view.display(d.rows());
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
                new Callable<DailyLog>() {
                    @Override
                    public DailyLog call() {
                        // Runs in the background: ask the service for data or perform the requested
                        // change.
                        return service.find(id);
                    }
                },
                new Consumer<DailyLog>() {
                    @Override
                    public void accept(DailyLog v) {
                        Ui.details(
                                frame,
                                "Daily log details",
                                "ID: "
                                        + v.id()
                                        + "\nUser: #"
                                        + v.userId()
                                        + "\nDate: "
                                        + Ui.display(v.date())
                                        + "\nFlow: "
                                        + v.flow()
                                        + "\nMood: "
                                        + v.mood()
                                        + "\nPain: "
                                        + v.pain()
                                        + "\nNotes: "
                                        + Objects.toString(v.notes(), "—"));
                    }
                });
    }

    // Prepare the add/edit dialog and connect Save to the appropriate service call.
    private void edit(DailyLog log) {
        Tasks.run(
                frame,
                new Consumer<Boolean>() {
                    @Override
                    public void accept(Boolean busy) {
                        view.busy(busy);
                    }
                },
                new Callable<List<User>>() {
                    @Override
                    public List<User> call() {
                        // Runs in the background: ask the service for data or perform the requested
                        // change.
                        return users.list(null, null, null);
                    }
                },
                new Consumer<List<User>>() {
                    @Override
                    public void accept(List<User> options) {
                        DailyLogFormDialog d = new DailyLogFormDialog(frame, options, log);
                        d.onSave(
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        int owner = d.owner();
                                        String date = d.date(),
                                                flow = d.flow(),
                                                mood = d.mood(),
                                                pain = d.pain(),
                                                notes = d.notes();
                                        Tasks.run(
                                                d,
                                                new Consumer<Boolean>() {
                                                    @Override
                                                    public void accept(Boolean busy) {
                                                        d.busy(busy);
                                                    }
                                                },
                                                new Callable<Integer>() {
                                                    @Override
                                                    public Integer call() {
                                                        // Runs in the background: ask the service
                                                        // for data or perform the requested change.
                                                        LocalDate day =
                                                                Validation.date(date, false);
                                                        int p = Validation.number(pain, "Pain");
                                                        if (log == null)
                                                            return service.add(
                                                                    owner, day, flow, mood, p,
                                                                    notes);
                                                        service.update(
                                                                log.id(), day, flow, mood, p,
                                                                notes);
                                                        return log.id();
                                                    }
                                                },
                                                new Consumer<Integer>() {
                                                    @Override
                                                    public void accept(Integer id) {
                                                        d.dispose();
                                                        refresh();
                                                    }
                                                });
                                    }
                                });
                        d.setVisible(true);
                    }
                });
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
                new Callable<Integer>() {
                    @Override
                    public Integer call() {
                        // Runs in the background: ask the service for data or perform the requested
                        // change.
                        return service.affected(id);
                    }
                },
                new Consumer<Integer>() {
                    @Override
                    public void accept(Integer count) {
                        if (Ui.confirm(
                                frame,
                                "Delete daily log #" + id + " and its " + count + " symptom(s)?"))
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
                                            refresh();
                                        }
                                    });
                    }
                });
    }
}
