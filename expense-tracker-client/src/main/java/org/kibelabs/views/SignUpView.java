package org.kibelabs.views;

import org.kibelabs.utils.Utilities;
import org.kibelabs.utils.ViewNavigator;
import org.kibelabs.controllers.SignUpController;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class SignUpView {
    private Label expenseTrackerLabel = new Label("Expense Tracker");
    private TextField nameField = new TextField();
    private TextField usernameField = new TextField();
    private PasswordField passwordField = new PasswordField();
    private PasswordField confirmPasswordField = new PasswordField();
    private Button signUpButton = new Button("Sign Up");
    private Label loginLabel = new Label("Already have an account? Login here.");

    public void show() {
        Scene scene = createScene();
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());

        new SignUpController(this);
        ViewNavigator.switchViews(scene);
    }

    private Scene createScene() {
        VBox mainContainerBox = new VBox(74);
        mainContainerBox.getStyleClass().addAll("main-background");
        mainContainerBox.setAlignment(Pos.TOP_CENTER);

        expenseTrackerLabel.getStyleClass().addAll("header", "text-white");

        VBox signUpFormBox = createSignUpForm();

        mainContainerBox.getChildren().addAll(expenseTrackerLabel, signUpFormBox);

        return new Scene(mainContainerBox, Utilities.APP_WIDTH, Utilities.APP_HEIGHT);
    }

    private VBox createSignUpForm() {
        VBox signUpFormBox = new VBox(30);
        signUpFormBox.setAlignment(Pos.CENTER);

        nameField.setPromptText("Name");
        nameField.getStyleClass().addAll("field-background", "text-light-gray", "text-size-lg", "rounded-border");
        nameField.setMaxWidth(473);

        usernameField.setPromptText("Username");
        usernameField.getStyleClass().addAll("field-background", "text-light-gray", "text-size-lg", "rounded-border");
        usernameField.setMaxWidth(473);

        passwordField.setPromptText("Password");
        passwordField.getStyleClass().addAll("field-background", "text-light-gray", "text-size-lg", "rounded-border");
        passwordField.setMaxWidth(473);

        confirmPasswordField.setPromptText("Confirm Password");
        confirmPasswordField.getStyleClass().addAll("field-background", "text-light-gray", "text-size-lg",
                "rounded-border");
        confirmPasswordField.setMaxWidth(473);

        signUpButton.getStyleClass().addAll("text-size-lg", "bg-light-blue", "text-white", "text-weight-700",
                "rounded-border");
        signUpButton.setMaxWidth(473);

        loginLabel.getStyleClass().addAll("text-size-md", "text-light-gray", "text-underline", "link-text");

        signUpFormBox.getChildren().addAll(nameField, usernameField, passwordField, confirmPasswordField, signUpButton,
                loginLabel);

        return signUpFormBox;
    }

    public Label getExpenseTrackerLabel() {
        return expenseTrackerLabel;
    }

    public void setExpenseTrackerLabel(Label expenseTrackerLabel) {
        this.expenseTrackerLabel = expenseTrackerLabel;
    }

    public TextField getNameField() {
        return nameField;
    }

    public void setNameField(TextField nameField) {
        this.nameField = nameField;
    }

    public TextField getUsernameField() {
        return usernameField;
    }

    public void setUsernameField(TextField usernameField) {
        this.usernameField = usernameField;
    }

    public PasswordField getPasswordField() {
        return passwordField;
    }

    public void setPasswordField(PasswordField passwordField) {
        this.passwordField = passwordField;
    }

    public PasswordField getConfirmPasswordField() {
        return confirmPasswordField;
    }

    public void setConfirmPasswordField(PasswordField confirmPasswordField) {
        this.confirmPasswordField = confirmPasswordField;
    }

    public Button getSignUpButton() {
        return signUpButton;
    }

    public void setSignUpButton(Button signUpButton) {
        this.signUpButton = signUpButton;
    }

    public Label getLoginLabel() {
        return loginLabel;
    }

    public void setLoginLabel(Label loginLabel) {
        this.loginLabel = loginLabel;
    }

}
