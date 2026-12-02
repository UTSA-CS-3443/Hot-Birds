package edu.utsa.cs3443.hotbirds;

import javafx.application.Application;

/**
 * Starts the Hot Birds application.
 * <p>
 * This is a separate class from {@link HotBirdsApplication} so the app can be
 * run from a plain {@code main} method, even when the JavaFX runtime is not set
 * up as a module.
 *
 * @author Jacob Martinez
 * @author Zaid Haq
 * @author Makaila Poolas
 * @author Daniel Morman
 */
public class Launcher {

    /**
     * Launches the JavaFX application.
     *
     * @param args command-line arguments, passed on to JavaFX
     */
    public static void main(String[] args) {
        Application.launch(HotBirdsApplication.class, args);
    }
}
