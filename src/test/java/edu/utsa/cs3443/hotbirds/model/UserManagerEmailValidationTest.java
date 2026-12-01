package edu.utsa.cs3443.hotbirds.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests that {@link UserManager#createUser(User)} rejects badly formatted email
 * addresses and addresses that are already registered, ignoring case.
 */
class UserManagerEmailValidationTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void createUserRejectsEmailWithoutCompleteDomainSuffix() throws IOException {
        UserManager userManager = new UserManager(temporaryDirectory.resolve("users.csv").toFile());

        assertFalse(userManager.createUser(
                new User("Test", "User", "testuser", "safe-password", "test43@gmail")));
    }

    @Test
    void createUserAcceptsEmailWithCompleteDomainSuffix() throws IOException {
        UserManager userManager = new UserManager(temporaryDirectory.resolve("users.csv").toFile());

        assertTrue(userManager.createUser(
                new User("Test", "User", "testuser", "safe-password", "test43@gmail.com")));
    }

    @Test
    void createUserRejectsEmailAlreadyRegisteredIgnoringCase() throws IOException {
        UserManager userManager = new UserManager(temporaryDirectory.resolve("users.csv").toFile());

        assertTrue(userManager.createUser(
                new User("First", "User", "firstuser", "first-password", "test43@gmail.com")));
        assertFalse(userManager.createUser(
                new User("Second", "User", "seconduser", "second-password", "Test43@Gmail.com")));
    }
}
