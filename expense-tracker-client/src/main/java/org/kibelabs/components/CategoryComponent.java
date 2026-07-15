package org.kibelabs.components;

import org.kibelabs.controllers.DashboardController;
import org.kibelabs.models.TransactionCategory;
import org.kibelabs.utils.SQLUtils;
import org.kibelabs.utils.Utilities;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.input.MouseEvent;
import javafx.event.EventHandler;

public class CategoryComponent extends HBox {
    private DashboardController dashboardController;
    private TransactionCategory transactionCategory;

    private TextField categoryTextField;
    private ColorPicker colorPicker;
    private Button editButton, saveButton, deleteButton;

    private boolean isEditing;

    public CategoryComponent(DashboardController dashboardController, TransactionCategory transactionCategory) {
        this.dashboardController = dashboardController;
        this.transactionCategory = transactionCategory;

        setSpacing(10);
        setAlignment(Pos.CENTER_LEFT);
        getStyleClass().addAll("rounded-border", "field-background", "padding-10px");

        categoryTextField = new TextField();
        categoryTextField.setText(transactionCategory.getCategoryName());
        categoryTextField.setMaxWidth(Double.MAX_VALUE);
        categoryTextField.setEditable(false);
        HBox.setHgrow(categoryTextField, Priority.ALWAYS);
        categoryTextField.getStyleClass().addAll("field-background", "text-size-md", "text-light-gray");

        colorPicker = new ColorPicker();
        colorPicker.setDisable(true);
        colorPicker.setValue(Color.valueOf(transactionCategory.getCategoryColor()));
        colorPicker.getStyleClass().addAll("text-size-sm");

        editButton = new Button("Edit");
        editButton.setMinWidth(50);
        editButton.getStyleClass().addAll("text-size-sm");
        editButton.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent mouseEvent) {
                handleToggle();
            }
        });

        saveButton = new Button("Save");
        saveButton.setMinWidth(50);
        saveButton.getStyleClass().addAll("text-size-sm");
        saveButton.setVisible(false);
        saveButton.setManaged(false);
        saveButton.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent mouseEvent) {
                handleToggle();

                // extract data
                String newCatgoryName = categoryTextField.getText();
                String newCategoryColor = Utilities.getHexColorValue(colorPicker);

                // update database
                SQLUtils.putTransactionCategory(transactionCategory.getId(), newCatgoryName, newCategoryColor);

                // refreshes the dashboard
                dashboardController.fetchUserData();
            }
        });

        deleteButton = new Button("Del");
        deleteButton.setMinWidth(50);
        deleteButton.getStyleClass().addAll("text-size-sm", "bg-light-red", "text-white");
        deleteButton.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent mouseEvent) {
                if (!SQLUtils.deleteTransactionCategoryById(transactionCategory.getId())) {
                    return;
                }

                // remove this component from the dialog
                setVisible(false);
                setManaged(false);

                if (getParent() instanceof VBox) {
                    ((VBox) getParent()).getChildren().remove(CategoryComponent.this);
                }
            }
        });

        getChildren().addAll(categoryTextField, colorPicker, editButton, saveButton, deleteButton);
    }

    private void handleToggle() {
        if (!isEditing) {
            isEditing = true;

            // enable the category text field
            categoryTextField.setEditable(true);
            categoryTextField.setStyle("-fx-background-color: #fff; -fx-text-fill: #000");

            // enable the color picker
            colorPicker.setDisable(false);

            // hide the edit button
            editButton.setVisible(false);
            editButton.setManaged(false);

            // display the save button
            saveButton.setVisible(true);
            saveButton.setManaged(true);
        } else {
            isEditing = false;

            // disable the category text field
            categoryTextField.setEditable(false);
            categoryTextField.setStyle("-fx-background-color: #515050; -fx-text-fill: #BEB9B9");

            // disable the color picker
            colorPicker.setDisable(true);

            // display the edit button
            editButton.setVisible(true);
            editButton.setManaged(true);

            // hide the save button
            saveButton.setVisible(false);
            saveButton.setManaged(false);
        }
    }
}
