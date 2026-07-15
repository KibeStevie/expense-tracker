package org.kibelabs.controllers;

import java.net.HttpURLConnection;

import org.kibelabs.utils.ApiResponse;
import org.kibelabs.utils.SQLUtils;
import org.kibelabs.utils.Utilities;
import org.kibelabs.views.LoginView;
import org.kibelabs.views.SignUpView;

import com.google.gson.JsonObject;

import javafx.event.EventHandler;
import javafx.scene.control.Alert;
import javafx.scene.input.MouseEvent;

public class SignUpController {
    private SignUpView signUpView;

    public SignUpController(SignUpView signUpView) {
        this.signUpView = signUpView;
        initialize();
    }

    private void initialize() {
        signUpView.getSignUpButton().setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent mouseEvent) {
                if (!validateInput()) {
                    Utilities.showAlertDialog(Alert.AlertType.ERROR,
                            "Please fill in all fields and ensure passwords match.");
                    return;
                }

                String name = signUpView.getNameField().getText();
                String username = signUpView.getUsernameField().getText();
                String password = signUpView.getPasswordField().getText();

                JsonObject jsonData = new JsonObject();
                jsonData.addProperty("name", name);
                jsonData.addProperty("email", username);
                jsonData.addProperty("password", password);

                ApiResponse response = SQLUtils.postCreateUser(jsonData);

                switch (response.getStatusCode()) {

                    case HttpURLConnection.HTTP_CREATED:
                        Utilities.showAlertDialog(
                                Alert.AlertType.INFORMATION,
                                "Account created successfully!");
                        new LoginView().show();
                        break;

                    case HttpURLConnection.HTTP_CONFLICT:
                        Utilities.showAlertDialog(
                                Alert.AlertType.ERROR,
                                response.getMessage());
                        break;

                    default:
                        Utilities.showAlertDialog(
                                Alert.AlertType.ERROR,
                                response.getMessage().isEmpty()
                                        ? "Something went wrong."
                                        : response.getMessage());
                }
            }
        });

        signUpView.getLoginLabel().setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent mouseEvent) {
                new LoginView().show();
            }
        });
    }

    private boolean validateInput() {
        if (signUpView.getNameField().getText().isEmpty())
            return false;
        if (signUpView.getUsernameField().getText().isEmpty())
            return false;
        if (signUpView.getPasswordField().getText().isEmpty())
            return false;
        if (signUpView.getConfirmPasswordField().getText().isEmpty())
            return false;
        if (!signUpView.getPasswordField().getText().equals(signUpView.getConfirmPasswordField().getText()))
            return false;
        return true;
    }
}
