package edu.utsa.cs3443.hotbirds.model;

import edu.utsa.cs3443.hotbirds.util.CsvUtil;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Loads and persists user accounts, enforces account uniqueness rules, and
 * tracks the currently signed-in user.
 */
public class UserManager {
    // Holder initialization provides a lazily created, thread-safe shared manager.
    private static final class SharedInstance {
        private static final UserManager INSTANCE = createDefaultManager();
    }

    // The CSV's first line; written back out every save so the file stays readable
    private static final String HEADER = "Username,First name,Last name,Email Address,Password";

    private File usersFile;
    private final List<User> users = new ArrayList<>();
    private String activeUser;

    /** Loads accounts from the application's default {@code data/users.csv}. */
    public UserManager() {
        usersFile = defaultUsersFile().getAbsoluteFile();
        try {
            loadUsers();
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to load user accounts", exception);
        }
    }

    /**
     * Loads accounts from a specific CSV file.
     *
     * @param usersFile CSV file used to load and persist accounts
     * @throws IOException if the file cannot be read
     */
    public UserManager(File usersFile) throws IOException {
        setUserFile(usersFile);
    }

    /**
     * Returns the lazily initialized application-wide account manager.
     *
     * @return shared account manager
     */
    public static UserManager shared() {
        return SharedInstance.INSTANCE;
    }

    /**
     * Adds an account if required fields are present and its username, email,
     * and password are not already used. Persistence failures roll back the
     * in-memory addition.
     *
     * @param user account to create
     * @return {@code true} if the account was created, otherwise {@code false}
     * @throws IOException if the updated account file cannot be written
     */
    public synchronized boolean createUser(User user) throws IOException {
        Objects.requireNonNull(user, "user");
        if (user.getUsername().isBlank() || user.getEmail().isBlank()
                || !user.hasPassword() || findByUsername(user.getUsername()) != null
                || findByEmail(user.getEmail()) != null
                || isPasswordAlreadyInUse(user.getPassword())) {
            return false;
        }

        users.add(user);
        try {
            updateUserFile();
            return true;
        } catch (IOException exception) {
            // Keep memory consistent with disk if persistence fails.
            users.remove(user);
            throw exception;
        }
    }

    /**
     * Checks whether any existing account uses the supplied password.
     *
     * @param password candidate password to check
     * @return {@code true} if an account already has that password
     */
    public synchronized boolean isPasswordAlreadyInUse(String password) {
        if (password == null) {
            return false;
        }

        String normalizedPassword = password.trim();
        for (User user : users) {
            if (user.passwordMatches(normalizedPassword)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Removes an account and clears its active session if necessary. If saving
     * fails, restores the account and session before propagating the error.
     *
     * @param user account to remove
     * @return {@code true} if the account was found and removed
     * @throws IOException if the updated account file cannot be written
     */
    public synchronized boolean deleteUser(User user) throws IOException {
        int userIndex = users.indexOf(user);
        if (userIndex < 0) {
            return false;
        }

        users.remove(userIndex);
        String previousActiveUser = activeUser;
        if (user.getUsername().equalsIgnoreCase(activeUser)) {
            activeUser = null;
        }

        try {
            updateUserFile();
            return true;
        } catch (IOException exception) {
            // Restore both the account list and session if the file update fails.
            users.add(userIndex, user);
            activeUser = previousActiveUser;
            throw exception;
        }
    }

    /**
     * Authenticates by username or email and records the active username on success.
     *
     * @param usernameOrEmail account username or email
     * @param password candidate password
     * @return {@code true} if the credentials match an account
     */
    public synchronized boolean login(String usernameOrEmail, String password) {
        if (usernameOrEmail == null || password == null) {
            return false;
        }

        User user = findByUsername(usernameOrEmail);
        if (user == null) {
            user = findByEmail(usernameOrEmail);
        }
        if (user == null || !user.passwordMatches(password)) {
            return false;
        }

        activeUser = user.getUsername();
        return true;
    }

    /** Clears the active account session. */
    public synchronized void logout() {
        activeUser = null;
    }

    /**
     * Switches the account CSV and reloads its contents. The current file is
     * retained if loading the replacement fails.
     *
     * @param usersFile CSV file to use
     * @throws IOException if the file cannot be read
     */
    public synchronized void setUserFile(File usersFile) throws IOException {
        File previousUsersFile = this.usersFile;
        this.usersFile = Objects.requireNonNull(usersFile, "usersFile")
                .getAbsoluteFile();
        try {
            loadUsers();
        } catch (IOException exception) {
            this.usersFile = previousUsersFile;
            throw exception;
        }
    }

    /** @return the CSV file currently used for accounts */
    public synchronized File getUserFile() {
        return usersFile;
    }

    /**
     * Writes the CSV header and all currently loaded accounts to disk.
     *
     * @throws IOException if the destination cannot be created or written
     */
    public synchronized void updateUserFile() throws IOException {
        Path destination = usersFile.toPath();
        Path parent = destination.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        List<String> rows = new ArrayList<>();
        rows.add(HEADER);
        for (User user : users) {
            rows.add(serialize(user));
        }
        Files.write(destination, rows, StandardCharsets.UTF_8);
    }

    /** @return username of the signed-in user, or {@code null} when signed out */
    public synchronized String getActiveUser() {
        return activeUser;
    }

    /**
     * Finds an account by username first, then by email, ignoring case.
     *
     * @param usernameOrEmail account username or email
     * @return matching account, or {@code null} if no account matches
     */
    public synchronized User findUser(String usernameOrEmail) {
        User user = findByUsername(usernameOrEmail);
        return user == null ? findByEmail(usernameOrEmail) : user;
    }

    private void loadUsers() throws IOException {
        Path path = usersFile.toPath();
        // Build a complete replacement before changing the in-memory list, so malformed data is not partially loaded.
        List<User> loadedUsers = new ArrayList<>();
        if (Files.exists(path)) {
            List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) { // line 0 is the header
                String line = lines.get(i);
                if (line.isBlank()) {
                    continue;
                }

                List<String> fields = CsvUtil.split(line);
                if (fields.size() != 5) {
                    System.out.println("Skipping bad user row at line " + (i + 1));
                    continue;
                }
                try {
                    loadedUsers.add(readUser(fields));
                } catch (IllegalArgumentException exception) {
                    System.out.println("Skipping bad user row at line " + (i + 1));
                }
            }
        }

        users.clear();
        users.addAll(loadedUsers);
        activeUser = null;
    }

    // Turns one CSV row into a User. The columns are read in header order:
    // Username, First name, Last name, Email Address, Password.
    private static User readUser(List<String> fields) {
        String username = fields.get(0);
        String firstName = fields.get(1);
        String lastName = fields.get(2);
        String email = fields.get(3);
        String password = fields.get(4);

        return new User(firstName, lastName, username, password, email);
    }

    // The first account with this username, or null if nobody has it
    private User findByUsername(String username) {
        if (username == null) {
            return null;
        }
        String wanted = username.trim();
        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(wanted)) {
                return user;
            }
        }
        return null;
    }

    // The first account with this email, or null if nobody has it
    private User findByEmail(String email) {
        if (email == null) {
            return null;
        }
        String wanted = email.trim();
        for (User user : users) {
            if (user.getEmail().equalsIgnoreCase(wanted)) {
                return user;
            }
        }
        return null;
    }

    // One account as a CSV row, in the same column order as the header
    private static String serialize(User user) {
        return String.join(",",
                CsvUtil.quote(user.getUsername()), CsvUtil.quote(user.getFirstName()),
                CsvUtil.quote(user.getLastName()), CsvUtil.quote(user.getEmail()),
                CsvUtil.quote(user.getPassword()));
    }



    private static File defaultUsersFile() {
        // The project's own accounts file, so new sign-ups land where the rest of the data lives.
        return Path.of("data", "users.csv").toFile();
    }

    private static UserManager createDefaultManager() {
        return new UserManager();
    }
}
