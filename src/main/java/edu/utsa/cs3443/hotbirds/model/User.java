package edu.utsa.cs3443.hotbirds.model;

/** Stores the profile and sign-in information associated with one account.
 *
 * @author Jacob Martinez
 * @author Zaid Haq
 * @author Makaila Poolas
 * @author Daniel Morman
 * */
public class User {
    private String firstName;
    private String lastName;
    private String username;
    private String password;
    private String email;

    /** Creates an account with empty profile and sign-in fields. */
    public User() {
        firstName = "";
        lastName = "";
        username = "";
        password = "";
        email = "";
    }

    /** Creates an account with profile details and sign-in credentials. */
    public User(String firstName, String lastName, String username, String password, String email) {
        this.firstName = normalize(firstName);
        this.lastName = normalize(lastName);
        this.username = normalize(username);
        this.password = normalize(password);
        this.email = normalize(email);
    }

    /** Creates an account with credentials but no supplied name. */
    public User(String username, String email, String password) {
        this("", "", username, password, email);
    }

    /** @return the trimmed combination of the first and last names */
    public String getName() {
        return (firstName + " " + lastName).trim();
    }

    /**
     * Splits a display name at its first space into first and last name.
     *
     * @param name full name to store; {@code null} is treated as empty
     */
    public void setName(String name) {
        String normalizedName = normalize(name);
        int separator = normalizedName.indexOf(' ');
        if (separator < 0) {
            firstName = normalizedName;
            lastName = "";
        } else {
            firstName = normalizedName.substring(0, separator);
            lastName = normalizedName.substring(separator + 1).trim();
        }
    }

    /** @return the account holder's first name */
    public String getFirstName() {
        return firstName;
    }

    /** Sets the first name, trimming whitespace and treating {@code null} as empty. */
    public void setFirstName(String firstName) {
        this.firstName = normalize(firstName);
    }

    /** @return the account holder's last name */
    public String getLastName() {
        return lastName;
    }

    /** Sets the last name, trimming whitespace and treating {@code null} as empty. */
    public void setLastName(String lastName) {
        this.lastName = normalize(lastName);
    }

    /** @return the account username */
    public String getUsername() {
        return username;
    }

    /** Sets the username, trimming whitespace and treating {@code null} as empty. */
    public void setUsername(String username) {
        this.username = normalize(username);
    }

    /** @return the account password */
    public String getPassword() {
        return password;
    }

    /** Sets the password, trimming whitespace and treating {@code null} as empty. */
    public void setPassword(String password) {
        this.password = normalize(password);
    }

    /** @return whether the account has a non-blank password */
    boolean hasPassword() {
        return !password.isBlank();
    }

    /** @return the account email address */
    public String getEmail() {
        return email;
    }

    /** Sets the email address, trimming whitespace and treating {@code null} as empty. */
    public void setEmail(String email) {
        this.email = normalize(email);
    }

    /**
     * Compares a candidate password to this account's stored password.
     *
     * @param candidate password to compare, or {@code null}
     * @return {@code true} when the non-null candidate exactly matches
     */
    public boolean passwordMatches(String candidate) {
        return candidate != null && password.equals(candidate);
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim();
    }
}
