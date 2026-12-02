package edu.utsa.cs3443.hotbirds;

import edu.utsa.cs3443.hotbirds.controllers.LoginController;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

/**
 * The JavaFX entry point for Hot Birds.
 * <p>
 * Sets up the main window with the app icons, a fixed 1024x768 size and the
 * login screen. The app always starts at the login screen because the other
 * screens show the signed-in user's name and records.
 *
 * @author Jacob Martinez
 * @author Zaid Haq
 * @author Makaila Poolas
 * @author Daniel Morman
 */
public class HotBirdsApplication extends Application {

    /**
     * Loads the login screen into the main window, passes the window to the
     * login controller so it can switch screens later, adds the app icons in
     * every size, and shows the window.
     *
     * @param stage the main window that JavaFX supplies
     * @throws IOException if the login screen layout cannot be loaded
     */
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HotBirdsApplication.class.getResource("layouts/login-screen.fxml"));

        Scene scene = new Scene(fxmlLoader.load(), 1024, 768);

        LoginController loginController = fxmlLoader.getController();
        loginController.setMainStage(stage);

        for (int size : new int[] {256, 128, 64, 48, 32, 16}) {
            stage.getIcons().add(new Image(Objects.requireNonNull(HotBirdsApplication.class.getResourceAsStream("images/icons/app-icon-" + size + ".png"))));
        }

        stage.setTitle("Hot Birds");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }
}
