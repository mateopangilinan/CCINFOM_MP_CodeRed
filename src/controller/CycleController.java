package controller;

import model.entity.*;
import model.service.*;

import utilities.Validation;

import view.*;

import java.time.Clock;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/**
 * CycleController.java
 *
 * Coordinates cycle filters, record details, add/edit dialogs and deletion confirmations. It
 * passes captured input to CycleService and refreshes CycleView after successful changes.
 */
public final class CycleController {
    private final MainFrame frame;
    private final CycleView view;
    private final CycleService service;
    private final UserService users;
    private final Clock clock;

    // Keep the view and services this controller will use.
    public CycleController(
            MainFrame frame, CycleView view, CycleService service, UserService users, Clock clock) {
        this.frame = frame;
        this.view = view;
        this.service = service;
        this.users = users;
        this.clock = clock;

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
                                new Callable<Cycle>() {
                                    @Override
                                    public Cycle call() {
                                        // Runs in the background: ask the service for data or
                                        // perform the requested change.
                                        return service.find(id);
                                    }
                                },
                                new Consumer<Cycle>() {
                                    @Override
                                    public void accept(Cycle value) {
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

    private record Loaded(List<User> users, List<Cycle> all, List<Cycle> rows) {}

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
                        var owners = users.list(null, null, null);
                        var all = service.list(null, null, null);
                        if (owner == null && year == null && month == null) {
                            return new Loaded(owners, all, all);
                        } else {
                            return new Loaded(owners, all, service.list(owner, year, month));
                        }
                    }
                },
                new Consumer<Loaded>() {
                    @Override
                    public void accept(Loaded d) {
                        view.users(d.users());
                        Set<Integer> years = new TreeSet<>();
                        years.add(LocalDate.now(clock).getYear());
                        for (Cycle cycle : d.all()) {
                            years.add(cycle.start().getYear());
                        }
                        view.years(years);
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
                new Callable<Cycle>() {
                    @Override
                    public Cycle call() {
                        // Runs in the background: ask the service for data or perform the requested
                        // change.
                        return service.find(id);
                    }
                },
                new Consumer<Cycle>() {
                    @Override
                    public void accept(Cycle v) {
                        Ui.details(
                                frame,
                                "Cycle details",
                                "ID: "
                                        + v.id()
                                        + "\nUser: #"
                                        + v.userId()
                                        + "\nStart: "
                                        + Ui.display(v.start())
                                        + "\nPeriod end: "
                                        + Ui.display(v.end())
                                        + "\nCycle length: "
                                        + Ui.display(v.length())
                                        + "\nNotes: "
                                        + Objects.toString(v.notes(), "—"));
                    }
                });
    }

    // Prepare the add/edit dialog and connect Save to the appropriate service call.
    private void edit(Cycle cycle) {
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
                        CycleFormDialog d = new CycleFormDialog(frame, options, cycle);
                        d.onSave(
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        int owner = d.owner();
                                        String start = d.start(), end = d.end(), notes = d.notes();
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
                                                        LocalDate s = Validation.date(start, false),
                                                                e = Validation.date(end, true);
                                                        if (cycle == null)
                                                            return service.add(owner, s, e, notes);
                                                        service.update(cycle.id(), s, e, notes);
                                                        return cycle.id();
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
        if (Ui.confirm(
                frame,
                "Delete cycle #"
                        + id
                        + " and recalculate cycle lengths and averages? Logs and saved estimates"
                        + " remain."))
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
                            // Runs in the background: ask the service for data or perform the
                            // requested change.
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
}
