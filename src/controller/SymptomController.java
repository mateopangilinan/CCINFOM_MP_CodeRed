package controller;

import model.entity.*;
import model.service.*;

import utilities.Validation;

import view.*;

import java.util.*;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/**
 * SymptomController.java
 *
 * Coordinates symptom forms, linked-log choices, filters and record actions. It asks services
 * for permitted options and updates SymptomView after background operations finish.
 */
public final class SymptomController {
    private final MainFrame frame;
    private final SymptomView view;
    private final SymptomService service;
    private final DailyLogService logs;
    private final UserService users;

    // Keep the view and services this controller will use.
    public SymptomController(
            MainFrame frame,
            SymptomView view,
            SymptomService service,
            DailyLogService logs,
            UserService users) {
        this.frame = frame;
        this.view = view;
        this.service = service;
        this.logs = logs;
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
                                new Callable<Symptom>() {
                                    @Override
                                    public Symptom call() {
                                        // Runs in the background: ask the service for data or
                                        // perform the requested change.
                                        return service.find(id);
                                    }
                                },
                                new Consumer<Symptom>() {
                                    @Override
                                    public void accept(Symptom value) {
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

    private record Loaded(List<User> users, List<Symptom> rows) {}

    // Capture the selected filters, load data in the background, then refresh this screen.
    public void refresh() {
        Integer owner = view.owner();
        String type = view.filter();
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
                        return new Loaded(users.list(null, null, null), service.list(owner, type));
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
                new Callable<Symptom>() {
                    @Override
                    public Symptom call() {
                        // Runs in the background: ask the service for data or perform the requested
                        // change.
                        return service.find(id);
                    }
                },
                new Consumer<Symptom>() {
                    @Override
                    public void accept(Symptom v) {
                        Ui.details(
                                frame,
                                "Symptom details",
                                "ID: "
                                        + v.id()
                                        + "\nLog: #"
                                        + v.logId()
                                        + "\nUser: #"
                                        + v.userId()
                                        + "\nSymptom: "
                                        + v.type()
                                        + "\nSeverity: "
                                        + v.severity());
                    }
                });
    }

    private record Options(List<DailyLog> logs, List<User> users) {}

    // Prepare the add/edit dialog and connect Save to the appropriate service call.
    private void edit(Symptom symptom) {
        Tasks.run(
                frame,
                new Consumer<Boolean>() {
                    @Override
                    public void accept(Boolean busy) {
                        view.busy(busy);
                    }
                },
                new Callable<Options>() {
                    @Override
                    public Options call() {
                        // Runs in the background: ask the service for data or perform the requested
                        // change.
                        return new Options(logs.list(null, null), users.list(null, null, null));
                    }
                },
                new Consumer<Options>() {
                    @Override
                    public void accept(Options options) {
                        if (options.logs().isEmpty()) {
                            Ui.info(frame, "Create a daily log before adding symptoms.");
                            return;
                        }
                        SymptomFormDialog d =
                                new SymptomFormDialog(
                                        frame, options.logs(), options.users(), symptom);
                        d.onSave(
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        int log = d.logId();
                                        String type = d.type(), severity = d.severity();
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
                                                        int s =
                                                                Validation.number(
                                                                        severity, "Severity");
                                                        if (symptom == null)
                                                            return service.add(log, type, s);
                                                        service.update(symptom.id(), log, type, s);
                                                        return symptom.id();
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
        if (Ui.confirm(frame, "Delete symptom #" + id + "?"))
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
