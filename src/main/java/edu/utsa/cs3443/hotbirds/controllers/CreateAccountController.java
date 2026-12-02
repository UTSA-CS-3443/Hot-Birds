package edu.utsa.cs3443.hotbirds.controllers;

import edu.utsa.cs3443.hotbirds.model.User;
import edu.utsa.cs3443.hotbirds.model.UserManager;
import edu.utsa.cs3443.hotbirds.util.EmailValidator;
import edu.utsa.cs3443.hotbirds.util.NavigationUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controls the create-account screen.
 * <p>
 * Checks that every required field is filled in, that the email address is
 * valid and that both passwords match. It then asks {@link UserManager} to
 * create the account and returns to the login screen with a status message.
 *
 * @author Jacob Martinez
 * @author Zaid Haq
 * @author Makaila Poolas
 * @author Daniel Morman
 */
public class CreateAccountController implements NavigationUtil.StageAware {

    /** The text field for the new user's first name. */
    @FXML
    private TextField firstNameField;

    /** The text field for the new user's last name. */
    @FXML
    private TextField lastNameField;

    /** The text field for the new user's username. */
    @FXML
    private TextField usernameField;

    /** The text field for the new user's email address. */
    @FXML
    private TextField emailField;

    /** The password field for the new user's password. */
    @FXML
    private PasswordField passwordField;

    /** The password field where the user types the password again to confirm it. */
    @FXML
    private PasswordField confirmPasswordField;

    /** The label that shows validation and save errors. */
    @FXML
    private Label errorLabel;

    /** The main application window, used to switch to other screens. */
    private Stage mainStage;

    /** Creates and saves the new account. */
    private UserManager userManager = UserManager.shared();

    /**
     * Gives this controller the main window so it can switch screens.
     *
     * @param mainStage the main application window
     */
    public void setMainStage(Stage mainStage) {
        this.mainStage = mainStage;
    }

    /**
     * Replaces the user manager this screen creates accounts with. The login
     * screen calls this so both screens share the same accounts.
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
        }
    }

    /**
     * Validates the form and requests account creation. The account manager
     * rejects an email address already registered to another account.
     */
    @FXML
    private void onCreateAccount() {
        // Do not create or persist an account until all form fields pass validation.
        if (!isInputValid()) {
            return;
        }

        User user = new User(firstNameField.getText(), lastNameField.getText(),
                usernameField.getText(), passwordField.getText(), emailField.getText());
        try {
            if (!userManager.createUser(user)) {
                errorLabel.setText("That username or email is already in use.");
                return;
            }
        } catch (IOException exception) {
            errorLabel.setText("Unable to save the account: " + exception.getMessage());
            return;
        }

        // Remove credentials from the form after successful account creation.
        passwordField.clear();
        confirmPasswordField.clear();
        showLoginScreen("Account created. You can now sign in.");
    }

    /**
     * Handles the Cancel button. Goes back to the login screen without
     * creating an account.
     */
    @FXML
    private void onCancel() {
        showLoginScreen("");
    }

    /**
     * Returns to the login screen, passes it this screen's user manager, and
     * shows a message there. Shows an error on this screen if the login screen
     * cannot be opened.
     *
     * @param statusMessage the message to show on the login screen, or an
     *                      empty string for no message
     */
    private void showLoginScreen(String statusMessage) {
        LoginController loginController = NavigationUtil.switchScreen(mainStage, "login-screen.fxml");
        if (loginController != null) {
            loginController.setUserManager(userManager);
            loginController.setStatusMessage(statusMessage);
        } else {
            errorLabel.setText("Unable to return to sign in.");
        }
    }

    /**
     * Checks the form and shows an error message for the first problem found.
     * The name, username, email and password fields must all be filled in, the
     * email must be a valid address, and both passwords must match.
     *
     * @return {@code true} if the form is valid, otherwise {@code false}
     * @throws IllegalStateException if the screen's controls were not loaded
     */
    private boolean isInputValid() {
        if (firstNameField == null || lastNameField == null || usernameField == null
                || emailField == null || passwordField == null
                || confirmPasswordField == null || errorLabel == null) {
            throw new IllegalStateException("Create-account screen controls are not initialized");
        }
        // Validate required values before checking format and matching passwords.
        if (firstNameField.getText().isBlank() || lastNameField.getText().isBlank()
                || usernameField.getText().isBlank() || emailField.getText().isBlank()
                || passwordField.getText().isBlank()) {
            errorLabel.setText("Name, username, email, and password are required.");
            return false;
        }
        if (!EmailValidator.isValid(emailField.getText())) {
            errorLabel.setText("Enter a valid email address.");
            return false;
        }
        if (!passwordField.getText().equals(confirmPasswordField.getText())) {
            errorLabel.setText("Passwords do not match.");
            return false;
        }
        return true;
    }

}
