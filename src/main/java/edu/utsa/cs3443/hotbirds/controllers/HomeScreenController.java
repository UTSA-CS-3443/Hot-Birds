package edu.utsa.cs3443.hotbirds.controllers;

import edu.utsa.cs3443.hotbirds.util.NavigationUtil;
import edu.utsa.cs3443.hotbirds.model.ObservationManager;
import edu.utsa.cs3443.hotbirds.model.User;
import edu.utsa.cs3443.hotbirds.model.UserManager;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.util.List;
import java.util.Map;

/**
 * Controller for the home screen (dashboard), loaded from {@code home-screen.fxml}.
 * <p>
 * Shows the signed-in user's contribution count, the community's total bird count,
 * and a "Species to Watch For" section listing the five most-counted species via ProgressBars. It also
 * handles navigation from the dashboard to the observations list, the add-observation
 * popup, the profile popup and logging out.
 *
 * @authors Jacob Martinez, Zaid Haq, Makaila Poolas, Daniel Mormon
 *
 */
public class HomeScreenController implements NavigationUtil.StageAware {

    /** Text color for the species stat lines (the lighter green). */
    private static final String ACCENT = "#388e3c";

    /** Fill color for the species progress bars (the sidebar's dark green). */
    private static final String BAR_COLOR = "#17352D";

    /** Total number of observations the signed-in user has contributed. */
    @FXML
    private Label contributions;

    /** Total number of birds counted by the whole community. */
    @FXML
    private Label totalCount;

    /** The small caption under the community total, e.g. "across 42 sightings". */
    @FXML
    private Label totalCaption;

    /** The "Name" button in the header; shows the user's first name and opens the profile. */
    @FXML
    private Button profileButton;

    // The five rows of the "Species to Watch For" card: container, name, stat line and bar.
    @FXML private VBox speciesRow1, speciesRow2, speciesRow3, speciesRow4, speciesRow5;
    @FXML private Label speciesName1, speciesName2, speciesName3, speciesName4, speciesName5;
    @FXML private Label speciesStat1, speciesStat2, speciesStat3, speciesStat4, speciesStat5;
    @FXML private ProgressBar speciesBar1, speciesBar2, speciesBar3, speciesBar4, speciesBar5;

    /** The application's main window, used for switching screens and owning popups. */
    private Stage mainStage;

    /**
     * Gives this controller the main window so it can switch screens and open popups.
     * Called by {@link NavigationUtil} after the FXML is loaded.
     *
     * @param mainStage the application's main {@link Stage}
     */
    @FXML
    public void setMainStage(Stage mainStage) {
        this.mainStage = mainStage;
    }

    /**
     * Called automatically by JavaFX once {@code home-screen.fxml} has loaded and all
     * {@code @FXML} fields are injected. The refresh() method fills the dashboard with current data.
     */
    @FXML
    public void initialize() {
        refresh();
    }

    /**
     * Fills in every number on the dashboard from the current observation data:
     * the community total and its caption, the user's contribution count, the
     * profile button's name, and the species card.
     * <p>
     * Each label is null-checked so the screen still loads if a node is missing
     * from the FXML.
     */
    private void refresh() {
        ObservationManager manager = ObservationManager.shared();
        String username = UserManager.shared().getActiveUser();

        if (totalCount != null) {
            // Every bird everyone counted, with a comma for thousands (1,470)
            totalCount.setText(String.format("%,d", manager.getTotalBirdsCounted()));
        }
        if (totalCaption != null) {
            // The data only covers one year, so say what the number is made of instead
            int sightings = manager.getTotalRecordCount();
            totalCaption.setText("across " + sightings + (sightings == 1 ? " sighting" : " sightings"));
        }
        if (contributions != null) {
            // How many sightings this user logged
            contributions.setText(String.format("%,d", manager.getRecordCountFor(username)));
        }
        if (profileButton != null) {
            profileButton.setText(displayName(username));
        }

        fillSpeciesCard(manager);
    }


    /**
     * Fills the five rows of the "Species to Watch For" card, biggest species first.
     * Each row shows the species name, its bird and sighting counts, and a bar showing
     * its share of every bird counted. Rows with no species to show are hidden.
     * <p>
     * Runs when the dashboard loads and again after an observation is added.
     *
     * @param manager the observation data to read the species totals from (collected from all total users)
     */
    private void fillSpeciesCard(ObservationManager manager) {
        if (speciesRow1 == null) {
            return; // Shows nothing if the first piece of the UI is missing.
        }

        // The controller holds the row's pieces as 20 separate @FXML fields. Bundling each
        // row's four nodes into one SpeciesRow lets the loop below work with one array
        SpeciesRow[] rows = {
                new SpeciesRow(speciesRow1, speciesName1, speciesStat1, speciesBar1),
                new SpeciesRow(speciesRow2, speciesName2, speciesStat2, speciesBar2),
                new SpeciesRow(speciesRow3, speciesName3, speciesStat3, speciesBar3),
                new SpeciesRow(speciesRow4, speciesName4, speciesStat4, speciesBar4),
                new SpeciesRow(speciesRow5, speciesName5, speciesStat5, speciesBar5)
        };

        // Species totals, already sorted biggest first by the manager
        Map<String, Integer> birdsBySpecies = manager.getBirdsBySpecies();

        // Copies the names into a list we can index
        List<String> species = List.copyOf(birdsBySpecies.keySet());

        // Every bird the community counted; each bar is measured against this
        int totalBirds = manager.getTotalBirdsCounted();

        for (int i = 0; i < rows.length; i++) {
            if (i >= species.size()) {
                rows[i].hide(); // fewer species than rows, so hide the leftovers
                continue;
            }
            String name = species.get(i);
            int birds = birdsBySpecies.get(name);
            // The last argument is this species' share of every bird counted, which sets
            // how far the bar fills. The check avoids dividing by zero on an empty file.
            rows[i].show(name, birds, manager.getSightingCountFor(name),
                    totalBirds == 0 ? 0 : (double) birds / totalBirds);
        }
    }


    /**
     * One row of the "Species to Watch For" card.
     * <p>
     * A record (a short way to write a class that only holds values) created so these four
     * nodes can travel together instead of being passed around separately.
     *
     * @param box  the container for the whole row; hidden when there is no species to show
     * @param name the label showing the species name
     * @param stat the label showing the bird and sighting counts
     * @param bar  the progress bar showing the species' share of all birds counted
     */
    private record SpeciesRow(VBox box, Label name, Label stat, ProgressBar bar) {

        /**
         * Takes the row off the screen and gives its space back to the rows above,
         * so no gap is left in the card.
         */
        void hide() {
            box.setVisible(false);  // stop drawing it
            box.setManaged(false);  // and stop the layout saving room for it, or a gap is left
        }

        /**
         * Shows the row and fills it with one species' numbers.
         * The stat line reads like "37 birds across 19 sightings".
         *
         * @param species   the species name
         * @param birds     total birds of this species counted by the community
         * @param sightings number of observations that recorded this species
         * @param share     this species' fraction of all birds counted, from 0.0 to 1.0;
         *                  sets how far the bar fills
         */
        void show(String species, int birds, int sightings, double share) {
            box.setVisible(true);
            box.setManaged(true);

            name.setText(species);
            // Reads like "37 birds across 19 sightings"
            stat.setText(plural(birds, "bird") + " across " + plural(sightings, "sighting"));
            stat.setTextFill(Color.web(ACCENT));

            bar.setProgress(share); // 0.0 is empty, 1.0 is full
            bar.setStyle("-fx-accent: " + BAR_COLOR + "; -fx-control-inner-background: #FFFFFF;");
        }

        /**
         * Joins a count and a word, adding an "s" only when needed
         * (for example "1 bird" or "2 birds").
         *
         * @param count the number to show
         * @param word  the singular form of the word
         * @return the count followed by the singular or plural word
         */
        private static String plural(int count, String word) {
            return count + " " + word + (count == 1 ? "" : "s");
        }
    }

    /**
     * Returns the name to show on the profile button.
     *
     * @param username the signed-in user's username; may be {@code null}
     * @return the user's first name if one is saved, otherwise the username,
     *         or {@code "Guest"} if no one is signed in
     */
    private String displayName(String username) {
        if (username == null || username.isBlank()) {
            return "Guest";
        }
        User user = UserManager.shared().findUser(username);
        if (user == null || user.getFirstName().isBlank()) {
            return username;
        }
        return user.getFirstName();
    }

    /**
     * Logs the current user out and returns to the login screen.
     *
     * @param event the click on the logout button
     */
    @FXML
    private void handleLogout(ActionEvent event) {
        UserManager.shared().logout();
        NavigationUtil.switchScreen(mainStage, "login-screen.fxml");
    }

    /**
     * Switches to the My Observations screen.
     *
     * @param event the mouse click on the observations area
     */
    @FXML
    private void handleObservations(MouseEvent event) {
        NavigationUtil.switchScreen(mainStage, "my-observations.fxml");
    }

    /**
     * Opens the add-observation popup and, once it closes, refreshes the dashboard
     * so the totals and species card include any new observation.
     */
    @FXML
    private void handleAdd() {
        NavigationUtil.showPopup(mainStage, "add-observation.fxml");
        refresh();
    }

    /**
     * Opens the profile popup for the signed-in user.
     *
     * @param event the click on the profile (name) button
     */
    @FXML
    private void handleUser(ActionEvent event) {
        NavigationUtil.showPopup(mainStage, "profile-screen.fxml");
    }

}
