package edu.utsa.cs3443.hotbirds.controllers;

import edu.utsa.cs3443.hotbirds.model.Observation;
import edu.utsa.cs3443.hotbirds.model.ObservationManager;
import edu.utsa.cs3443.hotbirds.model.User;
import edu.utsa.cs3443.hotbirds.model.UserManager;
import edu.utsa.cs3443.hotbirds.util.NavigationUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controller for the "My Observations" screen ({@code my-observations.fxml}).
 * <p>
 * Shows the signed-in user's bird observations in a {@link ListView}, keeps the
 * record count labels up to date, and handles adding, editing and deleting
 * observations through popups, as well as navigating to other screens.
 */
public class MyObservationsController implements NavigationUtil.StageAware {
    @FXML private ListView<Observation> listView;
    @FXML private Label logLabel;      // "MAYA'S LOG" above the page title
    @FXML private Label recordsLabel;  // "12 records" under the card heading
    @FXML private Label footerLabel;   // "Showing 12 of 46 records" at the bottom
    @FXML private Button profileButton; // the "Name" button in the header

    // The one manager the whole app shares, so adds and deletes show up everywhere
    private final ObservationManager manager = ObservationManager.shared();
    private final ObservableList<Observation> observations = FXCollections.observableArrayList();
    private Stage mainStage;

    /**
     * Sets the stage this screen is displayed in, used as the owner for popups
     * and as the target when switching screens.
     *
     * @param mainStage the stage showing this screen
     */
    @FXML
    public void setMainStage(Stage mainStage) {
        this.mainStage = mainStage;
    }

    /**
     * Called automatically when {@code my-observations.fxml} loads. Loads saved
     * observations from the CSV file, fills the list with the current user's
     * records, and sets the list up to draw each row with {@link ObservationCell}.
     */
    @FXML
    public void initialize() {
        // Read the CSV into the manager's ArrayList
        try {
            manager.loadObservations();
        } catch (IOException e) {
            e.printStackTrace();
        }
        refreshList(); // fills the list with this user's rows and updates the counts

        listView.setItems(observations);

        // Tells the ListView to build each row with the class below
        listView.setCellFactory(lv -> new ObservationCell());
    }

    /**
     * One cell of the ListView. The ListView reuses these as you scroll,
     * so each one loads observation-row.fxml once and then just refills it.
     */
    private class ObservationCell extends ListCell<Observation> {
        private Node root;                              // The row's layout
        private ObservationRowController rowController; // Controller for that layout

        /**
         * Creates a cell by loading the {@code observation-row.fxml} layout and
         * keeping a reference to its controller.
         *
         * @throws RuntimeException if the row layout cannot be loaded
         */
        ObservationCell() {
            try {
                FXMLLoader loader = new FXMLLoader(MyObservationsController.class.getResource("/edu/utsa/cs3443/hotbirds/layouts/observation-row.fxml"));
                root = loader.load();
                rowController = loader.getController();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        /**
         * Called by JavaFX whenever this cell is shown, scrolled to, or its data changes.
         * Fills the row with the observation's data, or clears it if the cell is empty.
         *
         * @param item  the observation to show in this cell, or {@code null}
         * @param empty {@code true} if this cell has no data to show
         */
        @Override
        public void updateItem(Observation item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setGraphic(null); // no data for this cell, so show nothing
            } else {
                // Fill the row, and point its Edit/Delete buttons at the methods below
                rowController.setData(item, MyObservationsController.this::edit, MyObservationsController.this::delete);
                setGraphic(root); // display the row
            }
        }
    }

    /**
     * Shows only the signed-in user's observations and updates the log title,
     * profile button and the two record count labels.
     * Called at startup and again after anything is added, edited or deleted.
     */
    private void refreshList() {
        String username = UserManager.shared().getActiveUser();

        observations.setAll(manager.getObservationsFor(username));

        int shown = observations.size();              // this user's records
        int total = manager.getTotalRecordCount();    // every record in the file

        if (logLabel != null) {
            logLabel.setText(displayName(username).toUpperCase() + "'S LOG");
        }
        if (profileButton != null) {
            profileButton.setText(displayName(username));
        }
        if (recordsLabel != null) {
            recordsLabel.setText(shown + (shown == 1 ? " record" : " records"));
        }
        if (footerLabel != null) {
            footerLabel.setText("Showing " + shown + " of " + total + " records");
        }
    }

    /**
     * Gets the name to show for a user: their first name if we have one,
     * otherwise their username, or "Guest" if no one is signed in.
     *
     * @param username the username to look up
     * @return the name to display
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
     * Runs when the New Observation button or nav item is clicked. Opens the
     * add observation popup, then refreshes the list in case one was saved.
     */
    @FXML
    private void handleAdd() {
        NavigationUtil.showPopup(mainStage, "add-observation.fxml");
        refreshList(); // the popup may have saved a new observation
    }

    /**
     * Opens the edit popup with the given observation's values already filled in,
     * then refreshes the list if it was changed or deleted from inside the popup.
     *
     * @param observation the observation to edit
     */
    @FXML
    public void edit(Observation observation) {
        // Open the edit popup with this row's values already filled in
        // The lambda runs on the popup's controller after it is built but before it opens,
        // which is the only chance to hand it this row; showPopup then waits for it to close.
        EditObservationController editor = NavigationUtil.showPopup(mainStage, "edit-observation.fxml", c -> c.setObservation(observation));
        if (editor != null && (editor.isChanged() || editor.isDeleted())) {
            refreshList(); // saved or deleted from inside the popup
        }
        listView.refresh();
    }

    /**
     * Asks the user to confirm, then deletes the given observation from the
     * list and the CSV file.
     *
     * @param observation the observation to delete
     */
    @FXML
    private void delete(Observation observation) {
        // Asks for confirmation, the popup's controller remembers whether the user confirmed
        ConfirmDeleteController confirm = NavigationUtil.showPopup(mainStage, "confirm-delete.fxml");
        if (confirm == null || !confirm.isConfirmed()) {
            return;
        }
        try {
            if (manager.deleteObservation(observation)) { // removes it from the ArrayList and the file
                refreshList();                            // redraws the list and the counts
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Opens the profile screen as a popup.
     *
     * @param event the button click event
     */
    @FXML
    private void handleUser(ActionEvent event) {
        NavigationUtil.showPopup(mainStage, "profile-screen.fxml");
    }

    /**
     * Switches to the home screen.
     *
     * @param event the mouse click event
     */
    @FXML
    private void handleHomeScreen(MouseEvent event) {
        NavigationUtil.switchScreen(mainStage, "home-screen.fxml");
    }

    /**
     * Logs the current user out and switches to the login screen.
     *
     * @param event the button click event
     */
    @FXML
    private void handleLogout(ActionEvent event) {
        UserManager.shared().logout();
        NavigationUtil.switchScreen(mainStage, "login-screen.fxml");
    }
}
