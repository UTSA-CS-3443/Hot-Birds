package edu.utsa.cs3443.hotbirds.controllers;

import edu.utsa.cs3443.hotbirds.model.Observation;
import edu.utsa.cs3443.hotbirds.model.ObservationManager;
import edu.utsa.cs3443.hotbirds.util.NavigationUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;

/**
 * Controller for the Confirm Observation screen.
 * <p>
 * Shows the user a photo of the bird for the observation they just
 * entered. From here the user can confirm the observation, which saves it to
 * the shared list and the CSV file, or cancel and go back to the Add
 * Observation screen to make changes or change the species.
 *
 * @author Jacob Martinez
 * @author Zaid Haq
 * @author Makaila Poolas
 * @author Daniel Morman
 */
public class ConfirmObservationController implements NavigationUtil.StageAware {

    /** Resource folder that holds one photo per bird species. */
    private static final String BIRD_IMAGES = "/edu/utsa/cs3443/hotbirds/images/birds/";

    /** The stage this screen is shown in. */
    private Stage mainStage;

    /** Shows the photo of the species the user entered. */
    @FXML private ImageView birdPhoto;

    /** Shows a one-line summary of the observation for the user to view before confirmation. */
    @FXML private Label summaryLabel;

    /** The observation waiting to be confirmed and saved. */
    private Observation pending;

    /** {@code true} once the user confirmed and the observation was written. */
    private boolean saved;

    /**
     * Sets the stage this screen is shown in, so the controller can switch
     * screens or close the window.
     *
     * @param mainStage the stage that displays this screen
     */
    @FXML
    public void setMainStage(Stage mainStage) {
        this.mainStage = mainStage;
    }

    /**
     * Sets the observation to confirm and fills in the screen with its details.
     * <p>
     * Called by the Add Observation screen with the observation the user just
     * entered. Displays the matching bird photo and a summary showing the
     * count, species, location and date. If {@code observation} is
     * {@code null}, the screen is left blank.
     *
     * @param observation the observation the user entered
     */
    public void setObservation(Observation observation) {
        this.pending = observation;
        if (observation == null) {
            return;
        }
        setImageView(observation.getSpecies());
        if (summaryLabel != null) {
            summaryLabel.setText(observation.getCount() + " × " + observation.getSpecies()
                    + " at " + observation.getLocation() + " on " + observation.getDisplayDate());
        }
    }

    /**
     * Returns whether the user confirmed the observation and it was saved.
     * <p>
     * The My Observations screen can check this to decide whether to refresh
     * its list.
     *
     * @return {@code true} if the observation was added to the shared list
     *         and written to the CSV file; {@code false} otherwise
     */
    public boolean isSaved() { return saved; }

    /**
     * Returns the observation waiting to be confirmed.
     *
     * @return the pending {@link Observation}, or {@code null} if none has been set
     */
    public Observation getObservation() { return pending; }

    /**
     * Shows the photo for the given bird species in the image view.
     * <p>
     * The image is loaded from the {@link #BIRD_IMAGES} resource folder and
     * must be named after the species, e.g. {@code "American Goldfinch.png"}.
     * If the image can't be found, the image view is cleared and a message
     * is printed to the console. Nothing happens if the image view or the
     * bird type is {@code null}.
     *
     * @param birdType the species name, matching the image file name without
     *                 the {@code .png} extension
     */
    @FXML
    public void setImageView(String birdType) {
        if (birdPhoto == null || birdType == null) {
            return;
        }
        // Each species has a photo named after it, e.g. "American Goldfinch.png"
        String path = BIRD_IMAGES + birdType + ".png";
        InputStream stream = getClass().getResourceAsStream(path);
        if (stream == null) {
            System.out.println("Image not found: " + path);
            birdPhoto.setImage(null);
            return;
        }
        birdPhoto.setImage(new Image(stream));
    }

    /**
     * Cancels the confirmation and goes back to the Add Observation screen.
     * <p>
     * The pending observation is passed back so everything the user typed
     * is still filled in.
     */
    @FXML
    private void handleCancel() {
        // Back to the add screen, with everything the user typed still filled in
        AddObservationController add = NavigationUtil.switchScreen(mainStage, "add-observation.fxml");
        if (add != null) {
            add.setObservation(pending);
        }
    }

    /**
     * Confirms the pending observation, saves it, and closes the window.
     * <p>
     * The observation is added to the shared {@link ObservationManager} list
     * and written to the CSV file. The result is stored so callers can check
     * it with {@link #isSaved()}. If writing the file fails, the stack trace
     * is printed and the window still closes.
     */
    @FXML
    private void handleNext() {
        // Confirmed: add it to the shared list and write the CSV, then close the popup
        try {
            if (pending != null) {
                saved = ObservationManager.shared().saveNewObservation(pending);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        mainStage.close();
    }
}
