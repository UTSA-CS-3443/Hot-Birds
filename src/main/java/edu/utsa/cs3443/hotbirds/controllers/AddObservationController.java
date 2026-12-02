package edu.utsa.cs3443.hotbirds.controllers;

import edu.utsa.cs3443.hotbirds.model.Observation;
import edu.utsa.cs3443.hotbirds.model.UserManager;
import edu.utsa.cs3443.hotbirds.util.NavigationUtil;
import edu.utsa.cs3443.hotbirds.util.ObservationForm;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;

/**
 * Controller for the Add Observation popup.
 * <p>
 * Lets the user enter a new bird observation: species, quantity, date, time
 * and location. When the user clicks Next, the form is checked and, if every
 * field is valid, the Confirm Observation screen is shown in the same popup.
 * If the user goes back from that screen, their entries are put back on the
 * form.
 *
 * @author Jacob Martinez
 * @author Zaid Haq
 * @author Makaila Poolas
 * @author Daniel Morman
 */
public class AddObservationController implements NavigationUtil.StageAware {
    @FXML private ComboBox<String> speciesBox;
    @FXML private DatePicker datePicker;
    @FXML private TextField timeField, quantityField, locationField;
    @FXML private Label errorLabel;

    /** The popup window this screen is shown in. */
    private Stage mainStage;

    /**
     * The observation built from the form when the user clicks Next, or the
     * one passed back from the confirm screen. Used so Go back can put the
     * values back on the form.
     */
    private Observation pending;

    /**
     * Sets the popup window this screen is shown in, so the controller can
     * switch screens or close it.
     *
     * @param mainStage the stage that displays this popup
     */
    public void setMainStage(Stage mainStage) { this.mainStage = mainStage; }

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
     * Puts an observation the user already entered back on the form.
     * <p>
     * Used when the user clicks Go back on the Confirm Observation screen,
     * so they can change their entries without typing everything again.
     * Does nothing if {@code observation} is {@code null}.
     *
     * @param observation the observation to show on the form
     */
    public void setObservation(Observation observation) {
        if (observation == null) {
            return;
        }
        pending = observation;
        speciesBox.setValue(observation.getSpecies());
        quantityField.setText(Integer.toString(observation.getCount()));
        timeField.setText((observation.getTime() + " " + observation.getAmPm()).trim());
        locationField.setText(observation.getLocation());
        datePicker.setValue(ObservationForm.parseDate(observation.getDate()));
    }

    /**
     * Closes the popup without saving anything.
     */
    @FXML
    private void handleCancel() {
        mainStage.close();
    }

    /**
     * Checks the form and moves on to the Confirm Observation screen.
     * <p>
     * Builds an {@link Observation} for the active user from the values on
     * the form. If a field is missing or invalid (for example, the quantity
     * isn't a number or the time isn't like "6:40 AM"), an error message is
     * shown and the user stays on this screen. Otherwise the confirm screen
     * is shown in the same popup and given the new observation.
     */
    @FXML
    private void handleNext() {
        // Turn what's on the form into an Observation; null means something was missing
        Observation entered = ObservationForm.build(
                UserManager.shared().getActiveUser(),
                speciesBox.getValue(), quantityField.getText(),
                datePicker.getValue(), timeField.getText(), locationField.getText());

        if (entered == null) {
            showError("Please fill in every field (quantity must be a number, time like 6:40 AM).");
            return;
        }
        pending = entered;

        // Show the confirm screen inside this same popup, and hand it the observation
        ConfirmObservationController confirm =
                NavigationUtil.switchScreen(mainStage, "confirm-observation.fxml");
        if (confirm != null) {
            confirm.setObservation(pending);
        }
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
