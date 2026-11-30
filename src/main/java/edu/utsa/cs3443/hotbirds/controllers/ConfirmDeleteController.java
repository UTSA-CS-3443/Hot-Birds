package edu.utsa.cs3443.hotbirds.controllers;

import edu.utsa.cs3443.hotbirds.util.NavigationUtil;
import javafx.fxml.FXML;
import javafx.stage.Stage;

public class ConfirmDeleteController implements NavigationUtil.StageAware {
    private Stage mainStage;
    private boolean confirmed;

    @FXML
    public void setMainStage(Stage mainStage) {
        this.mainStage = mainStage;
    }

    // True only if the user clicked "Yes, delete"; read by the screen that opened this popup
    public boolean isConfirmed() {
        return confirmed;
    }

    @FXML
    private void handleCancel() {
        mainStage.close();
    }

    @FXML
    private void handleNext() {
        confirmed = true;
        mainStage.close();
    }

}
