package controller;

import model.entity.Session;
import model.service.AuthService;

import view.*;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

/**
 * LoginController.java
 *
 * Connects the login and registration buttons to AuthService. It reads form values, runs
 * authentication in the background and hands a successful session back to App.
 */
public final class LoginController {
    private final MainFrame frame;
    private final LoginView view;
    private final AuthService auth;
    private final Consumer<Session> signedIn;

    // Keep the view and services this controller will use.
    public LoginController(
            MainFrame frame, LoginView view, AuthService auth, Consumer<Session> signedIn) {
        this.frame = frame;
        this.view = view;
        this.auth = auth;
        this.signedIn = signedIn;
        // Each listener calls one controller method; the view only reports the button click.
        view.onLogin(
                new Runnable() {
                    @Override
                    public void run() {
                        signIn();
                    }
                });
        view.onRegister(
                new Runnable() {
                    @Override
                    public void run() {
                        showRegistration();
                    }
                });
    }

    // Read the fields on the screen thread and hand authentication to a background worker.
    private void signIn() {
        String email = view.email();
        char[] password = view.password();
        // Remove the password from the visible form after capturing it for this login attempt.
        view.clearPassword();
        Tasks.run(
                frame,
                new Consumer<Boolean>() {
                    @Override
                    public void accept(Boolean busy) {
                        view.busy(busy);
                    }
                },
                new Callable<Session>() {
                    @Override
                    public Session call() {
                        // Runs in the background: ask the service for data or perform the requested
                        // change.
                        return auth.login(email, password);
                    }
                },
                signedIn);
    }

    // Open the registration dialog and connect Save to the register method.
    private void showRegistration() {
        UserFormDialog dialog = new UserFormDialog(frame, null, false, true);
        dialog.onSave(
                new Runnable() {
                    @Override
                    public void run() {
                        register(dialog);
                    }
                });
        dialog.setVisible(true);
    }

    // Capture the form values, register in the background, then close the dialog on success.
    private void register(UserFormDialog dialog) {
        String name = dialog.nameInput();
        String email = dialog.email();
        char[] password = dialog.password();
        char[] confirmation = dialog.confirmation();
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
                        // Runs in the background: ask the service for data or perform the requested
                        // change.
                        return auth.register(name, email, password, confirmation);
                    }
                },
                new Consumer<Integer>() {
                    @Override
                    public void accept(Integer id) {
                        dialog.dispose();
                        Ui.info(
                                frame,
                                "Account #"
                                        + id
                                        + " created. Sign in with your email and password.");
                    }
                });
    }
}
