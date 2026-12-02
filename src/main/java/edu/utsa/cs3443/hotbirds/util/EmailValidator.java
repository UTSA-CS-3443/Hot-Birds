package edu.utsa.cs3443.hotbirds.util;

import java.util.regex.Pattern;

/**
 * Validates the basic syntax of email addresses used for account registration.
 *
 * <p>This checks formatting only; it does not verify that a mailbox exists or
 * can receive messages.</p>
 *
 * @author Jacob Martinez
 * @author Zaid Haq
 * @author Makaila Poolas
 * @author Daniel Morman
 */
public final class EmailValidator {
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^(?=.{1,254}$)(?=.{1,64}@)[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+"
                    + "(?:\\.[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+)*@"
                    + "(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+"
                    + "[A-Za-z]{2,63}$");

    private EmailValidator() {
    }

    /**
     * Checks that an email has a non-empty local part, a structurally valid
     * dotted domain, and a suffix containing at least two letters.
     *
     * @param email address to check; {@code null} is invalid
     * @return {@code true} when the address matches the supported syntax
     */
    public static boolean isValid(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }
}
