package controller;

import model.entity.*;
import model.service.*;
import model.service.PredictionService.Generated;

import utilities.Validation;

import view.*;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

import javax.swing.JOptionPane;

/**
 * PredictionController.java
 *
 * Coordinates manual prediction records and generated estimates, including duplicate
 * confirmations. It calls PredictionService and displays saved values without performing prediction
 * calculations itself.
 */
public final class PredictionController {
    private final MainFrame frame;
    private final PredictionView view;
    private final PredictionService service;
    private final UserService users;

    // Keep the view and services this controller will use.
    public PredictionController(
            MainFrame frame, PredictionView view, PredictionService service, UserService users) {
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
        view.onGenerate(
                new Runnable() {
                    @Override
                    public void run() {
                        chooseGenerate();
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
                                new Callable<Prediction>() {
                                    @Override
                                    public Prediction call() {
                                        // Runs in the background: ask the service for data or
                                        // perform the requested change.
                                        return service.find(id);
                                    }
                                },
                                new Consumer<Prediction>() {
                                    @Override
                                    public void accept(Prediction value) {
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

    private record Loaded(List<User> users, List<Prediction> all, List<Prediction> rows) {}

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
                        years.add(service.today().getYear());
                        for (Prediction prediction : d.all()) {
                            years.add(prediction.date().getYear());
                        }
                        view.years(years);
                        view.display(d.rows());
                    }
                });
    }

    // Build the detail text from the saved prediction rather than recalculating its dates.
    private String description(Prediction v) {
        return "ID: "
                + v.id()
                + "\nUser: #"
                + v.userId()
                + "\nPrediction date: "
                + Ui.display(v.date())
                + "\nEstimated start: "
                + Ui.display(v.start())
                + "\nEstimated end: "
                + Ui.display(v.end())
                + "\nHistorical variability: ±"
                + v.range()
                + " days\nMethod / observation count: "
                + v.method()
                + "\n\n"
                + "With one observation variability cannot be established. This is an estimate, not"
                + " a calibrated probability or contraception calculation.";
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
                new Callable<Prediction>() {
                    @Override
                    public Prediction call() {
                        // Runs in the background: ask the service for data or perform the requested
                        // change.
                        return service.find(id);
                    }
                },
                new Consumer<Prediction>() {
                    @Override
                    public void accept(Prediction v) {
                        Ui.details(frame, "Saved estimate", description(v));
                    }
                });
    }

    // Prepare the add/edit dialog and connect Save to the appropriate service call.
    private void edit(Prediction prediction) {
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
                        PredictionFormDialog d =
                                new PredictionFormDialog(
                                        frame, options, prediction, service.today());
                        d.onSave(
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        int owner = d.owner();
                                        String date = d.date(),
                                                start = d.start(),
                                                end = d.end(),
                                                range = d.range();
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
                                                                e = Validation.date(end, false);
                                                        int r = Validation.number(range, "Range");
                                                        if (prediction == null)
                                                            return service.add(
                                                                    owner,
                                                                    Validation.date(date, false),
                                                                    s,
                                                                    e,
                                                                    r);
                                                        service.update(prediction.id(), s, e, r);
                                                        return prediction.id();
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

    // Ask which account to generate for, using only the options supplied by the service.
    private void chooseGenerate() {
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
                        if (options.isEmpty()) {
                            Ui.info(frame, "No available users.");
                            return;
                        }
                        User selected;
                        if (options.size() == 1) {
                            selected = options.getFirst();
                        } else {
                            selected =
                                    (User)
                                            JOptionPane.showInputDialog(
                                                    frame,
                                                    "Generate for:",
                                                    "Generate saved estimate",
                                                    JOptionPane.QUESTION_MESSAGE,
                                                    null,
                                                    options.toArray(),
                                                    options.getFirst());
                        }
                        if (selected != null) generate(selected.id(), false);
                    }
                });
    }

    // Request an estimate in the background and handle an existing identical saved estimate.
    private void generate(int owner, boolean duplicate) {
        Tasks.run(
                frame,
                new Consumer<Boolean>() {
                    @Override
                    public void accept(Boolean busy) {
                        view.busy(busy);
                    }
                },
                new Callable<Generated>() {
                    @Override
                    public Generated call() {
                        // Runs in the background: ask the service for data or perform the requested
                        // change.
                        return service.generate(owner, duplicate);
                    }
                },
                new Consumer<Generated>() {
                    @Override
                    public void accept(Generated result) {
                        if (!result.saved()) {
                            if (Ui.confirm(
                                    frame,
                                    "Identical same-day estimate already exists:\n\n"
                                            + description(result.prediction())
                                            + "\n\nSave another copy?")) generate(owner, true);
                        } else {
                            refresh();
                            Ui.details(frame, "Estimate saved", description(result.prediction()));
                        }
                    }
                });
    }

    // Get confirmation before asking the service to delete the selected record.
    private void delete() {
        int id = view.selectedId();
        if (Ui.confirm(frame, "Delete saved estimate #" + id + "?"))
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
