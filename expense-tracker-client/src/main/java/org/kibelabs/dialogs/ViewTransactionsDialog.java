package org.kibelabs.dialogs;

import java.time.Month;
import java.util.List;

import org.kibelabs.components.TransactionComponent;
import org.kibelabs.controllers.DashboardController;
import org.kibelabs.models.Transaction;
import org.kibelabs.utils.SQLUtils;

import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

public class ViewTransactionsDialog extends CustomDialog {
    private DashboardController dashboardController;
    private String monthName;

    public ViewTransactionsDialog(DashboardController dashboardController, String monthName) {
        super(dashboardController.getUser());
        this.dashboardController = dashboardController;
        this.monthName = monthName;

        setTitle("View Transactions");
        setWidth(815);
        setHeight(500);

        ScrollPane transactionScrollPane = createTransactionScrollPane();
        getDialogPane().setContent(transactionScrollPane);
    }

    private ScrollPane createTransactionScrollPane() {
        VBox vBox = new VBox(20);

        ScrollPane scrollPane = new ScrollPane(vBox);
        scrollPane.setMinHeight(getHeight() - 40);
        scrollPane.setFitToWidth(true);

        List<Transaction> monthTransactions = SQLUtils.getAllTransactionsByUserId(
                dashboardController.getUser().getId(),
                dashboardController.getCurrentYear(),
                Month.valueOf(monthName).getValue());

        if (monthTransactions != null) {
            for (Transaction transaction : monthTransactions) {
                TransactionComponent transactionComponent = new TransactionComponent(
                        dashboardController,
                        transaction);
                transactionComponent.getStyleClass().addAll("border-light-gray");

                vBox.getChildren().add(transactionComponent);
            }
        }

        return scrollPane;
    }
}
