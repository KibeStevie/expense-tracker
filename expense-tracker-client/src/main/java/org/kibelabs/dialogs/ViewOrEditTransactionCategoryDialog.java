package org.kibelabs.dialogs;

import org.kibelabs.controllers.DashboardController;
import org.kibelabs.models.User;

import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

public class ViewOrEditTransactionCategoryDialog extends CustomDialog {
    private DashboardController dashboardController;

    public ViewOrEditTransactionCategoryDialog(User user, DashboardController dashboardController) {
        super(user);
        this.dashboardController = dashboardController;

        // configure the dialog
        setTitle("View Categories");
        setWidth(815);
        setHeight(500);

        ScrollPane mainContainer = createMainContainerContent();
        getDialogPane().setContent(mainContainer);
    }

    private ScrollPane createMainContainerContent() {
        VBox dialogVBox = new VBox(20);

        ScrollPane scrollPane = new ScrollPane(dialogVBox);
        scrollPane.setMinHeight(getHeight() - 40);
        scrollPane.setFitToWidth(true);

        // List<TransactionCategory> transactionCategories =
        // SqlUtil.getAllTransactionCategoriesByUser(user);
        // for(TransactionCategory transactionCategory : transactionCategories){
        // CategoryComponent categoryComponent = new
        // CategoryComponent(dashboardController, transactionCategory);
        // dialogVBox.getChildren().add(categoryComponent);
        // }

        return scrollPane;
    }
}
