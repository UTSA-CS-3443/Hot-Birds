package edu.utsa.cs3443.hotbirds.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

import java.io.IOException;
import java.util.function.Consumer;

/**
 * All screen changes and popups go through the public methods here:
 * <ul>
 *   <li>{@code switchScreen} - replaces what a window is showing (dashboard -&gt; my observations)</li>
 *   <li>{@code showPopup}    - opens a modal popup on top of a window (add observation)</li>
 * </ul>
 *
 * @author Jacob Martinez
 * @author Zaid Haq
 * @author Makaila Poolas
 * @author Daniel Morman
 */
public class NavigationUtil {
    // Absolute path, so this class can live in any package
    private static final String LAYOUTS = "/edu/utsa/cs3443/hotbirds/layouts/";

    /**
     * Implemented by controllers that need to know which Stage their screen is shown in.
     * {@link NavigationUtil} calls {@link #setMainStage(Stage)} right after loading the screen.
     */
    public interface StageAware {
        /**
         * Gives the controller the stage its screen is shown in.
         *
         * @param stage the stage displaying the controller's screen
         */
        void setMainStage(Stage stage);
    }

    /** Prevents creating instances of this utility class. */
    private NavigationUtil() { }

    /**
     * Switches the given stage to another screen, e.g. {@code switchScreen(stage, "my-observations.fxml")}.
     * If the stage is a popup, it is resized to fit the new screen and re-centered over its owner.
     *
     * @param stage    the stage whose screen should change
     * @param fxmlName the file name of the layout to load, inside the layouts folder
     * @param <T>      the type of the new screen's controller
     * @return the new screen's controller (so the caller can pass it data), or {@code null} if loading failed
     */
    public static <T> T switchScreen(Stage stage, String fxmlName) {
        try {
            FXMLLoader loader = new FXMLLoader(NavigationUtil.class.getResource(LAYOUTS + fxmlName));
            Parent root = loader.load();
            T controller = loader.getController();
            if (controller instanceof StageAware aware) {
                aware.setMainStage(stage);
            }

            Scene oldScene = stage.getScene();
            Scene scene = new Scene(root);
            if (oldScene != null) {
                scene.setFill(oldScene.getFill()); // keeps a transparent popup transparent
            }
            stage.setScene(scene);

            if (stage.getOwner() != null) { // a popup: resize to the new screen and re-center it
                stage.sizeToScene();
                centerOnOwner(stage);
            }
            return controller;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Opens a popup centered over the owner window, e.g. {@code showPopup(stage, "add-observation.fxml")}.
     * Waits until the popup is closed, then returns its controller so the caller can read results from it.
     *
     * @param owner    the window the popup opens over and blocks
     * @param fxmlName the file name of the popup's layout, inside the layouts folder
     * @param <T>      the type of the popup's controller
     * @return the popup's controller, or {@code null} if loading failed
     */
    public static <T> T showPopup(Window owner, String fxmlName) {
        return showPopup(owner, fxmlName, null);
    }

    /**
     * Same as {@link #showPopup(Window, String)}, but runs {@code setUp} on the popup's
     * controller before the popup appears. Use it to hand the popup its data, e.g. the
     * row being edited, since the popup blocks everything until it closes.
     *
     * @param owner    the window the popup opens over and blocks
     * @param fxmlName the file name of the popup's layout, inside the layouts folder
     * @param setUp    code to run on the popup's controller before it is shown, or {@code null}
     * @param <T>      the type of the popup's controller
     * @return the popup's controller, or {@code null} if loading failed
     */
    public static <T> T showPopup(Window owner, String fxmlName, Consumer<T> setUp) {
        try {
            FXMLLoader loader = new FXMLLoader(NavigationUtil.class.getResource(LAYOUTS + fxmlName));
            Parent root = loader.load();

            Stage dialog = new Stage();
            dialog.initOwner(owner);
            dialog.initModality(Modality.APPLICATION_MODAL); // blocks the main window until closed
            dialog.initStyle(StageStyle.TRANSPARENT);        // no title bar, allows rounded corners

            Scene scene = new Scene(root);
            scene.setFill(Color.TRANSPARENT);
            dialog.setScene(scene);

            T controller = loader.getController();
            if (controller instanceof StageAware aware) {
                aware.setMainStage(dialog); // lets the popup close itself or switch its own screen
            }
            if (setUp != null && controller != null) {
                setUp.accept(controller); // fill the popup in before it is shown
            }

            dialog.setOnShown(e -> centerOnOwner(dialog)); // size is only known once shown
            dialog.showAndWait();
            return controller;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Moves a stage so it sits centered over its owner window. Does nothing if
     * the stage has no owner.
     *
     * @param stage the stage to center
     */
    private static void centerOnOwner(Stage stage) {
        Window owner = stage.getOwner();
        if (owner == null) {
            return;
        }
        stage.setX(owner.getX() + (owner.getWidth() - stage.getWidth()) / 2);
        stage.setY(owner.getY() + (owner.getHeight() - stage.getHeight()) / 2);
    }
}
