package com.estateconnect.app.validation;

/**
 * Validation limits and patterns shared by the request DTOs and entities.
 *
 * <p>Keeping them in one place means every form follows the same rules and the
 * Angular frontend ({@code shared/validation-rules.ts}) can mirror them
 * exactly. Values are compile-time constants so they can be used inside
 * annotations such as {@code @Size} and {@code @Pattern}.</p>
 */
public final class ValidationRules {

    // ---- Accounts ----
    public static final int USERNAME_MIN = 3;
    public static final int USERNAME_MAX = 50;
    /** Letters, digits, spaces and underscores. */
    public static final String USERNAME_PATTERN = "^[A-Za-z0-9_ ]+$";

    public static final int EMAIL_MAX = 100;
    /** Stricter than @Email alone: requires a domain with a dot, e.g. name@site.com. */
    public static final String EMAIL_PATTERN = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    public static final int PASSWORD_MIN = 8;
    public static final int PASSWORD_MAX = 20;
    /** At least one letter and one digit, no spaces. */
    public static final String PASSWORD_PATTERN = "^(?=.*[A-Za-z])(?=.*\\d)\\S+$";

    /** Exactly 10 digits. */
    public static final String MOBILE_PATTERN = "^[0-9]{10}$";

    // ---- Property ----
    public static final int TITLE_MIN = 3;
    public static final int TITLE_MAX = 100;
    public static final int DESCRIPTION_MIN = 10;
    public static final int DESCRIPTION_MAX = 2000;
    public static final int LOCATION_MIN = 2;
    public static final int LOCATION_MAX = 100;
    /** Upper bound for a price, to reject typos with extra zeros (1000 crore). */
    public static final String PRICE_MAX = "10000000000";
    public static final String PROPERTY_TYPE_PATTERN = "^(Residential|Commercial)$";
    public static final String PROPERTY_STATUS_PATTERN = "^(Available|Sold)$";

    // ---- Inquiry ----
    public static final int MESSAGE_MIN = 10;
    /** Column size of inquiry text fields. */
    public static final int TEXT_COLUMN_MAX = 255;
    public static final int CONTACT_MIN = 5;
    public static final int ADMIN_RESPONSE_MIN = 5;
    public static final String PRIORITY_PATTERN = "^(Low|Medium|High)$";
    public static final String INQUIRY_STATUS_PATTERN = "^(Pending|Resolved|Closed)$";
    /** Must contain an email address or a 10-digit phone number (or both). */
    public static final String CONTACT_PATTERN =
            "(?s).*([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}|(?<!\\d)\\d{10}(?!\\d)).*";

    private ValidationRules() {
        // constants only
    }
}
