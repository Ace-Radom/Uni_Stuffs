package edu.kit.kastel.model;

public class User {
    private static final String FSTR_USER_TO_STRING = "%s (%s), %s";
    private static final String FSTR_USER_SHOW_PRIFILE = "Username: %s\nDisplay name: %s\nAccount type: %s";

    private static final String REGEX_VALID_USERNAME = "^[a-zA-Z0-9_]{3,20}$";

    private String username;
    private String displayName;
    private AccountType accountType;

    public User(String username, String displayName, AccountType accountType) {
        this.username = username;
        this.displayName = (displayName != null && !displayName.isBlank()) ? displayName : username;
        this.accountType = accountType;
    }

    public User(String username, AccountType accountType) {
        this(username, null, accountType);
    }

    public String getUsername() {
        return this.username;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public AccountType getAccountType() {
        return this.accountType;
    }

    public boolean setDisplayName(String displayName) {
        if (displayName == null || displayName.isBlank()) {
            return false;
        }
        if (displayName == this.displayName) {
            return false;
        }
        this.displayName = displayName;
        return true;
    }

    public boolean setAccountType(AccountType accountType) {
        if (accountType == null) {
            return false;
        }
        if (accountType == this.accountType) {
            return false;
        }
        this.accountType = accountType;
        return true;
    }

    public String toString() {
        return FSTR_USER_TO_STRING.formatted(this.username, this.displayName, this.accountType);
    }

    public String showProfile() {
        return FSTR_USER_SHOW_PRIFILE.formatted(this.username, this.displayName, this.accountType);
    }

    public boolean equals(Object o) {
        if (o instanceof User user) {
            return user.username.equalsIgnoreCase(this.username);
        }
        return false;
    }

    public int hashCode() {
        return this.username.toLowerCase().hashCode();
    }

    public static boolean isValidUsername(String username) {
        return username != null && username.matches(REGEX_VALID_USERNAME);
    }
}
