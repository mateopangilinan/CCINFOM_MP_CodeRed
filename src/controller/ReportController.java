package controller;

import model.entity.*;
import model.service.*;

import view.*;

import java.util.*;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

/**
 * ReportController.java
 *
 * Loads report selector options, reads the chosen report and date filters and requests results
 * from ReportService. It displays summary or prediction-detail tables when the background work
 * finishes.
 */
public final class ReportController {
    private final MainFrame frame;
    private final ReportView view;
    private final ReportService service;
    private final UserService users;
    private final CycleService cycles;
    private final DailyLogService logs;
    private final PredictionService predictions;

    // Keep the view and services this controller will use.
    public ReportController(
            MainFrame frame,
            ReportView view,
            ReportService service,
            UserService users,
            CycleService cycles,
            DailyLogService logs,
            PredictionService predictions) {
        this.frame = frame;
        this.view = view;
        this.service = service;
        this.users = users;
        this.cycles = cycles;
        this.logs = logs;
        this.predictions = predictions;

        view.onGenerate(
                new Runnable() {
                    @Override
                    public void run() {
                        generate(false);
                    }
                });
        view.onDetails(
                new Runnable() {
                    @Override
                    public void run() {
                        generate(true);
                    }
                });
    }

    private record Options(List<User> users, Set<Integer> years) {}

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
                new Callable<Options>() {
                    @Override
                    public Options call() {
                        // Runs in the background: ask the service for data or perform the requested
                        // change.
                        List<User> all = users.list(null, null, null);
                        Set<Integer> years = new TreeSet<>();
                        years.add(service.today().getYear());
                        for (User user : all) {
                            years.add(user.createdAt().getYear());
                        }
                        for (Cycle cycle : cycles.list(null, null, null)) {
                            years.add(cycle.start().getYear());
                        }
                        for (DailyLog log : logs.list(null, null)) {
                            years.add(log.date().getYear());
                        }
                        for (Prediction prediction : predictions.list(null, null, null)) {
                            years.add(prediction.date().getYear());
                        }
                        return new Options(all, years);
                    }
                },
                new Consumer<Options>() {
                    @Override
                    public void accept(Options d) {
                        view.options(d.users(), d.years());
                    }
                });
    }

    // Read the report selectors, run the service in the background and display its returned table.
    private void generate(boolean details) {
        String report = view.report();
        Integer owner = view.owner(), year = view.year(), month = view.month();
        Tasks.run(
                frame,
                new Consumer<Boolean>() {
                    @Override
                    public void accept(Boolean busy) {
                        view.busy(busy);
                    }
                },
                new Callable<ReportData>() {
                    @Override
                    public ReportData call() {
                        // Runs in the background: ask the service for data or perform the requested
                        // change.
                        return service.generate(report, owner, year, month, details);
                    }
                },
                new Consumer<ReportData>() {
                    @Override
                    public void accept(ReportData data) {
                        view.asOf(service.today());
                        if (details) view.details(data);
                        else
                            view.display(
                                    data,
                                    switch (report) {
                                        case "User Activity" ->
                                                "Daily logs in the selected month; users with zero"
                                                        + " logs included.";
                                        case "Cycle Regularity" ->
                                                "Completed cycle lengths attributed to their start"
                                                        + " year.";
                                        case "Monthly Symptom" ->
                                                "Symptoms by log month; all six types included.";
                                        default ->
                                                "Predictions by prediction year. Matching searches"
                                                    + " every cycle year. Unmatched estimates are"
                                                    + " excluded from mean error.";
                                    });
                    }
                });
    }
}
