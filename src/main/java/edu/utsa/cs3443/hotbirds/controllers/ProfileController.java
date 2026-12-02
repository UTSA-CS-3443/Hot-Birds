package edu.utsa.cs3443.hotbirds.controllers;

import edu.utsa.cs3443.hotbirds.model.User;
import edu.utsa.cs3443.hotbirds.model.UserManager;
import edu.utsa.cs3443.hotbirds.util.NavigationUtil;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Window;
import javafx.stage.Stage;

/** Displays the signed-in user's profile and handles profile-popup navigation.
 *
 * @author Jacob Martinez
 * @author Zaid Haq
 * @author Makaila Poolas
 * @author Daniel Morman
 * */
public class ProfileController implements NavigationUtil.StageAware {
    @FXML
    private Label usernameLabel;

    @FXML
    private Label fullNameLabel;

    @FXML
    private Label emailLabel;

    @FXML
    private Stage mainStage;

    private UserManager userManager = UserManager.shared();

    /** Supplies the account manager used to load profile and session data. */
    public void setUserManager(UserManager userManager) {
        this.userManager = userManager;
    }

    /** Supplies the popup stage used when returning to the owning screen. */
    @FXML
    public void setMainStage(Stage mainStage) {
        this.mainStage = mainStage;
    }

    /**
     * Loads the active user's profile into the screen. If there is no active
     * user, the profile labels are cleared.
     */
    @FXML
    public void initialize() {
        User user = userManager.findUser(userManager.getActiveUser());
        if (user == null) {
            // The profile can be opened without an active session; keep the labels empty in that case.
            setProfileValues("", "", "");
            return;
        }

        // Accounts without a saved full name display their username instead.
        String name = user.getName().isBlank() ? user.getUsername() : user.getName();
        setProfileValues(user.getUsername(), name, user.getEmail());
    }

    /**
     * Ends the current session, clears the profile display, and navigates to
     * sign-in using the owner window when available.
     *
     * @param event logout action event
     */
    @FXML
    private void onLogOut(ActionEvent event) {
        userManager.logout();
        setProfileValues("", "", "");
        Window owner = mainStage.getOwner(); // Gets window that opened the profile popup.
        if (owner instanceof Stage ownerStage) {
            mainStage.close(); // Closes the profile popup.

            // Changes either dashboard or observation list page to login page.
            NavigationUtil.switchScreen(ownerStage, "login-screen.fxml");
        } else {
            // if the owner stage isn't there it opens on the current page.
            NavigationUtil.switchScreen(mainStage, "login-screen.fxml");
        }
    }

    /** Closes the profile popup and returns to the screen that opened it. */
    @FXML
    private void onReturnToDashboard(ActionEvent event) {
        mainStage.close();
    }

    /** Updates all profile labels, ignoring controls not present in the FXML. */
    private void setProfileValues(String username, String fullName, String email) {
        if (usernameLabel != null) usernameLabel.setText(username);
        if (fullNameLabel != null) fullNameLabel.setText(fullName);
        if (emailLabel != null) emailLabel.setText(email);
    }

}
