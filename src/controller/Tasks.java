package controller;

import exception.AppException;

import utilities.Validation;

import view.MainFrame;
import view.Ui;

import java.awt.Component;
import java.util.concurrent.*;
import java.util.function.*;

import javax.swing.SwingWorker;

/**
 * Tasks.java
 *
 * Runs controller service calls in a SwingWorker so database work does not freeze the interface.
 * It returns results to the Swing event thread, updates loading state and displays readable errors.
 */
final class Tasks {
    private Tasks() {}

    static <T> void run(
            Component parent, Consumer<Boolean> busy, Callable<T> work, Consumer<T> display) {
        // Block repeat actions while database work runs off Swing's event thread.
        busy.accept(true);
        MainFrame shell;
        if (parent instanceof MainFrame frame) {
            shell = frame;
        } else {
            shell = null;
        }
        if (shell != null) shell.beginWork();
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                // Only the service work runs here; Swing controls must be updated in done(), not
                // here.
                return work.call();
            }

            @Override
            protected void done() {
                if (shell != null) shell.endWork();
                busy.accept(false);
                try {
                    // done() runs on Swing's event thread, where components can be updated safely.
                    display.accept(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    Ui.error(parent, "Operation interrupted. Please retry.");
                } catch (ExecutionException e) {
                    // Unwrap the worker failure so the service's readable error can be shown.
                    Throwable cause = e.getCause();
                    String message =
                            "The operation could not be completed. Please check your inputs and"
                                    + " retry.";
                    if (cause instanceof AppException) {
                        message = cause.getMessage();
                    }
                    Ui.error(parent, message);
                } catch (AppException e) {
                    Ui.error(parent, e.getMessage());
                }
            }
        }.execute();
    }

    // Ask for an ID, check that it is a number, then hand it to the controller action.
    static void lookup(Component parent, IntConsumer lookup) {
        String value = Ui.id(parent);
        if (value == null) return;
        try {
            lookup.accept(Validation.number(value, "ID"));
        } catch (AppException e) {
            Ui.error(parent, e.getMessage());
        }
    }
}
