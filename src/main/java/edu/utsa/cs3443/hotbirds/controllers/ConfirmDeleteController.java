package edu.utsa.cs3443.hotbirds.controllers;

import edu.utsa.cs3443.hotbirds.util.NavigationUtil;
import javafx.fxml.FXML;
import javafx.stage.Stage;

/**
 * Controller for the Confirm Delete popup.
 * <p>
 * Asks the user to confirm before an observation is deleted. The popup does
 * not delete anything itself; it only records the user's choice. The screen
 * that opened it checks {@link #isConfirmed()} after the popup closes and
 * deletes the observation if the user agreed.
 * <p>
 * This is to prevent accidental deletion of an observation from a stray click.
 *
 * @author Jacob Martinez
 * @author Zaid Haq
 * @author Makaila Poolas
 * @author Daniel Mormon
 */
public class ConfirmDeleteController implements NavigationUtil.StageAware {
    /** The popup window this screen is shown in. */
    private Stage mainStage;

    /** {@code true} once the user clicks "Yes, delete". */
    private boolean confirmed;

    /**
     * Sets the popup window this screen is shown in, so the controller can
     * close it.
     *
     * @param mainStage the stage that displays this popup
     */
    @FXML
    public void setMainStage(Stage mainStage) {
        this.mainStage = mainStage;
    }

    /**
     * Returns whether the user confirmed the delete.
     * <p>
     * Read by the screen that opened this popup after the popup closes.
     *
     * @return {@code true} if the user clicked "Yes, delete";
     *         {@code false} if they canceled or closed the window
     */
    public boolean isConfirmed() {
        return confirmed;
    }

    /**
     * Cancels the delete and closes the popup without changing anything.
     */
    @FXML
    private void handleCancel() {
        mainStage.close();
    }

    /**
     * Confirms the delete and closes the popup.
     * <p>
     * Sets {@link #isConfirmed()} to {@code true} so the screen that opened
     * this popup knows to delete the observation.
     */
    @FXML
    private void handleNext() {
        confirmed = true;
        mainStage.close();
    }

}
