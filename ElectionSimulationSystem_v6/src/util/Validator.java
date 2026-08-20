package util;

/**
 * Central place for all input-validation rules used across the system.
 * Keeping the regex/rules here (instead of scattering them through Main)
 * means every menu that asks for a name, age, password, etc. enforces
 * exactly the same rule.
 */
public class Validator {

    public static final int MIN_AGE = 18;
    public static final int MAX_AGE = 104;
    public static final int MIN_PASSWORD_LENGTH = 6;

    // Letters and single spaces between words only, e.g. "Asha Rao".
    private static final String NAME_PATTERN = "^[A-Za-z]+(?: [A-Za-z]+)*$";

    // Letters only (no digits, no spaces) - used for party symbols like "U", "BJP".
    private static final String SYMBOL_PATTERN = "^[A-Za-z]+$";

    // At least one lowercase, one uppercase, one digit, min length MIN_PASSWORD_LENGTH.
    private static final String PASSWORD_PATTERN =
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{" + MIN_PASSWORD_LENGTH + ",}$";

    // Indian mobile format: exactly 10 digits, starting with 6-9.
    private static final String PHONE_PATTERN = "^[6-9]\\d{9}$";

    private Validator() {
        // utility class, no instances
    }

    /** Names must contain letters (and single spaces between words) only - no digits or symbols. */
    public static boolean isValidName(String name) {
        return name != null && name.trim().matches(NAME_PATTERN);
    }

    /** Ages must fall in the realistic human range this system supports. */
    public static boolean isValidAge(int age) {
        return age >= MIN_AGE && age <= MAX_AGE;
    }

    /**
     * Passwords must be at least 6 characters and mix uppercase, lowercase,
     * and digits (e.g. "Pass123").
     */
    public static boolean isValidPassword(String password) {
        return password != null && password.matches(PASSWORD_PATTERN);
    }

    /** Party names follow the same letters-only rule as person names (e.g. "Unity Party"). */
    public static boolean isValidPartyName(String name) {
        return isValidName(name);
    }

    /** Party symbols must be letters only - no digits (e.g. "U", "BJP"). */
    public static boolean isValidPartySymbol(String symbol) {
        return symbol != null && symbol.trim().matches(SYMBOL_PATTERN);
    }

    /** Constituency names follow the same letters-only rule as person/party names (e.g. "Guntur"). */
    public static boolean isValidConstituencyName(String name) {
        return isValidName(name);
    }

    /** Phone numbers must be exactly 10 digits, starting with 6-9 (Indian mobile format). */
    public static boolean isValidPhoneNumber(String phone) {
        return phone != null && phone.matches(PHONE_PATTERN);
    }

    public static String passwordRuleHint() {
        return "Password must be at least " + MIN_PASSWORD_LENGTH
                + " characters and include an uppercase letter, a lowercase letter, and a digit (e.g. Pass123).";
    }

    public static String nameRuleHint() {
        return "Name must contain letters only (no numbers or symbols).";
    }

    public static String ageRuleHint() {
        return "Age must be between " + MIN_AGE + " and " + MAX_AGE + ".";
    }

    public static String symbolRuleHint() {
        return "Party symbol must contain letters only (no numbers).";
    }

    public static String phoneRuleHint() {
        return "Phone number must be exactly 10 digits and start with 6-9.";
    }

    public static String constituencyRuleHint() {
        return "Constituency name must contain letters only (no numbers or symbols).";
    }
}
