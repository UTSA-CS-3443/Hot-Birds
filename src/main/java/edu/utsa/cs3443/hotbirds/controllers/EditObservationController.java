package edu.utsa.cs3443.hotbirds.controllers;

import edu.utsa.cs3443.hotbirds.model.Observation;
import edu.utsa.cs3443.hotbirds.model.ObservationManager;
import edu.utsa.cs3443.hotbirds.util.NavigationUtil;
import edu.utsa.cs3443.hotbirds.util.ObservationForm;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controller for the Edit Observation popup.
 * <p>
 * Shows an existing bird observation on a form so the user can change its
 * species, quantity, date, time or location, or delete it. Changes are saved
 * to the shared {@link ObservationManager} list and the CSV file. The screen
 * that opened this popup checks {@link #isChanged()} and {@link #isDeleted()}
 * after it closes to decide whether to refresh.
 *
 * @author Jacob Martinez
 * @author Zaid Haq
 * @author Makaila Poolas
 * @author Daniel Morman
 */
public class EditObservationController implements NavigationUtil.StageAware {

    private Stage mainStage;

    @FXML private DatePicker datePicker;
    @FXML private TextField locationField;
    @FXML private TextField quantityField;
    @FXML private ComboBox<String> speciesBox;
    @FXML private TextField timeField;
    @FXML private Label errorLabel; // optional: only shows a message if the FXML has it

    private Observation observation; // the row being edited
    private boolean changed;         // true if the edit was saved
    private boolean deleted;         // true if the user deleted it from here

    /**
     * Sets the popup window this screen is shown in, so the controller can
     * open the delete confirmation or close the window.
     *
     * @param mainStage the stage that displays this popup
     */
    @FXML
    public void setMainStage(Stage mainStage) {
        this.mainStage = mainStage;
    }

    /**
     * Sets up the form after the FXML file is loaded.
     * <p>
     * Fills the species list with the available birds and clears any
     * error message.
     */
    @FXML
    public void initialize() {
        speciesBox.setItems(FXCollections.observableArrayList(
                "American Goldfinch", "Eastern Bluebird", "Painted Bunting",
                "Spotted Towhee", "Red-breasted Nuthatch"
        ));
        showError("");
    }

    /**
     * Sets the observation to edit and fills the form with its current values.
     * <p>
     * Called by the observation list with the row the user clicked. If
     * {@code observation} is {@code null}, the form is left blank.
     *
     * @param observation the observation to edit
     */
    public void setObservation(Observation observation) {
        this.observation = observation;
        if (observation == null) {
            return;
        }
        speciesBox.setValue(observation.getSpecies());
        quantityField.setText(Integer.toString(observation.getCount()));
        timeField.setText((observation.getTime() + " " + observation.getAmPm()).trim());
        locationField.setText(observation.getLocation());
        datePicker.setValue(ObservationForm.parseDate(observation.getDate()));
    }

    /**
     * Returns whether the user saved changes to the observation.
     *
     * @return {@code true} if the edit was saved; {@code false} otherwise
     */
    public boolean isChanged() { return changed; }

    /**
     * Returns whether the user deleted the observation from this screen.
     *
     * @return {@code true} if the observation was deleted; {@code false} otherwise
     */
    public boolean isDeleted() { return deleted; }

    /**
     * Closes the popup without saving any changes.
     */
    @FXML
    private void handleCancel() {
        mainStage.close();
    }

    /**
     * Checks the form, saves the changes, and closes the popup.
     * <p>
     * The form is checked the same way as on the Add Observation screen. If a
     * field is missing or invalid, an error message is shown and the popup
     * stays open. Otherwise the new values are copied onto the observation
     * the list already holds and the CSV file is updated. If saving fails, an
     * error message is shown and the popup stays open. If there is no
     * observation to edit, the popup just closes.
     */
    @FXML
    private void handleNext() {
        if (observation == null) {
            mainStage.close();
            return;
        }
        // Read the form the same way the Add screen does, so the checks match
        Observation edited = ObservationForm.build(observation.getObserver(),
                speciesBox.getValue(), quantityField.getText(),
                datePicker.getValue(), timeField.getText(), locationField.getText());

        if (edited == null) {
            showError("Please fill in every field (quantity must be a number, time like 6:40 AM).");
            return;
        }

        // Copy the new values onto the row the list already holds, then save the file
        observation.setSpecies(edited.getSpecies());
        observation.setCount(edited.getCount());
        observation.setTime(edited.getTime());
        observation.setAmPm(edited.getAmPm());
        observation.setDate(edited.getDate());
        observation.setLocation(edited.getLocation());
        observation.setAddress(edited.getAddress());

        try {
            ObservationManager.shared().updateObservation(observation);
            changed = true;
        } catch (IOException e) {
            e.printStackTrace();
            showError("Couldn't save the changes.");
            return;
        }
        mainStage.close();
    }

    /**
     * Deletes the observation after the user confirms.
     * <p>
     * Opens the Confirm Delete popup. If the user cancels, nothing changes
     * and this popup stays open. If they confirm, the observation is removed
     * from the shared list and the CSV file, and this popup closes. If there
     * is no observation to delete, the popup just closes.
     */
    @FXML
    private void handleDelete() {
        if (observation == null) {
            mainStage.close();
            return;
        }
        ConfirmDeleteController confirm = NavigationUtil.showPopup(mainStage, "confirm-delete.fxml");
        if (confirm == null || !confirm.isConfirmed()) {
            return;
        }
        try {
            deleted = ObservationManager.shared().deleteObservation(observation);
        } catch (IOException e) {
            e.printStackTrace();
        }
        mainStage.close();
    }

    /**
     * Shows an error message on the form.
     * <p>
     * Pass an empty string to clear the message. If the error label isn't
     * available, a non-empty message is printed to the console instead.
     *
     * @param message the message to show, or {@code ""} to clear it
     */
    private void showError(String message) {
        if (errorLabel != null) {
            errorLabel.setText(message);
        } else if (!message.isEmpty()) {
            System.out.println(message);
        }
    }
}
