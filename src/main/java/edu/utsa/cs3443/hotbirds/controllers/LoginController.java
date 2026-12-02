package edu.utsa.cs3443.hotbirds.controllers;
//test comment 11/11/26 - zaid
import edu.utsa.cs3443.hotbirds.model.UserManager;
import edu.utsa.cs3443.hotbirds.util.NavigationUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controls the login screen.
 * <p>
 * Checks the entered email and password with {@link UserManager}, opens the
 * home screen when sign-in succeeds, shows an error message when it fails, and
 * opens the create-account screen on request.
 *
 * @author Jacob Martinez
 * @author Zaid Haq
 * @author Makaila Poolas
 * @author Daniel Morman
 */
public class LoginController implements NavigationUtil.StageAware {

    /** The text field where the user types their email address. */
    @FXML
    private TextField emailField;

    /** The password field where the user types their password. */
    @FXML
    private PasswordField passwordField;

    /** The label that shows sign-in errors and status messages. */
    @FXML
    private Label errorLabel;

    /** Checks sign-in details and tracks the signed-in user. */
    private UserManager userManager = UserManager.shared();

    /** The main application window, used to switch to other screens. */
    private Stage mainStage;

    /**
     * Replaces the user manager this screen signs users in with. Other screens
     * call this so they share the same accounts and signed-in user.
     *
     * @param userManager the user manager to use
     */
    public void setUserManager(UserManager userManager) {
        this.userManager = userManager;
    }

    /**
     * Clears the error label when the screen loads. JavaFX calls this
     * automatically after the FXML fields are injected.
     */
    @FXML
    public void initialize() {
        if (errorLabel != null) {
            errorLabel.setText("");
            //observationManager = ObservationManager.getInstance(); <-Just an idea for future use, not sure if I want to use
        }
    }

    /**
     * Gives this controller the main window so it can switch screens.
     *
     * @param mainStage the main application window
     */
    @FXML public void setMainStage(Stage mainStage) { this.mainStage = mainStage; }

    /**
     * Handles the Sign In button. Tries to sign in with the entered email and
     * password, clears the password field either way, and then opens the home
     * screen or shows an error message.
     *
     * @throws IllegalStateException if the screen's controls were not loaded
     */
    @FXML
    private void onSignIn() {
        if (emailField == null || passwordField == null || errorLabel == null) {
            throw new IllegalStateException("Login screen controls are not initialized");
        }
        // Clear the password immediately after authentication, whether the credentials match or not.
        boolean authenticated = userManager.login(emailField.getText(), passwordField.getText());
        passwordField.clear();
        if (authenticated) {
            NavigationUtil.switchScreen(mainStage, "home-screen.fxml");
        } else {
            errorLabel.setText("Email or password is incorrect.");
        }
    }

    /**
     * Handles the Create Account button. Opens the create-account screen and
     * passes it this screen's user manager, or shows an error message if the
     * screen cannot be opened.
     */
    @FXML
    private void onCreateAccount() {
        CreateAccountController createAccountController =
                NavigationUtil.switchScreen(mainStage, "create-account-screen.fxml");
        if (createAccountController != null) {
            createAccountController.setUserManager(userManager);
        } else if (errorLabel != null) {
            errorLabel.setText("Unable to open the create-account screen.");
        }
    }

    /**
     * Shows a message on the login screen, such as the confirmation shown
     * after an account is created.
     *
     * @param message the message to show, or an empty string to clear it
     */
    public void setStatusMessage(String message) {
        if (errorLabel != null) {
            errorLabel.setText(message);
        }
    }

}
