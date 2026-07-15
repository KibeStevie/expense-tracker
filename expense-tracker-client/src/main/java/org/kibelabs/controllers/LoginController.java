package org.kibelabs.controllers;

import org.kibelabs.utils.SQLUtils;
import org.kibelabs.utils.Utilities;
import org.kibelabs.views.DashboardView;
import org.kibelabs.views.LoginView;
import org.kibelabs.views.SignUpView;

import javafx.event.EventHandler;
import javafx.scene.control.Alert;
import javafx.scene.input.MouseEvent;

public class LoginController {
    private LoginView loginView;

    public LoginController(LoginView loginView) {
        this.loginView = loginView;
        initialize();
    }

    private void initialize() {
        loginView.getLoginButton().setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent mouseEvent) {
                if (!validateUser())
                    return;

                String email = loginView.getUsernameField().getText();
                String password = loginView.getPasswordField().getText();

                if (SQLUtils.postLoginUser(email, password)) {
                    Utilities.showAlertDialog(Alert.AlertType.INFORMATION, "Login Successful!");
                    new DashboardView(email).show();
                } else {
                    Utilities.showAlertDialog(Alert.AlertType.ERROR, "Failed to authenticate");
                }
            }
        });

        loginView.getSignupLabel().setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent mouseEvent) {
                new SignUpView().show();
            }
        });
    }

    private boolean validateUser() {
        // empty username
        if (loginView.getUsernameField().getText().isEmpty()) {
            return false;
        }

        // empty password
        if (loginView.getPasswordField().getText().isEmpty()) {
            return false;
        }

        return true;
    }
}
