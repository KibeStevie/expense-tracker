package org.kibelabs;

import org.kibelabs.utils.ViewNavigator;
import org.kibelabs.views.LoginView;

import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("Expense Tracker");
        ViewNavigator.setMainStage(stage);
        new LoginView().show();
    }

    public static void main(String[] args) {
        launch();
    }
}