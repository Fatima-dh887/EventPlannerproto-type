
package server;

import java.util.regex.Pattern;

public class SupplierValidator {

    private static final int MAX_EMAIL_LENGTH = 255;
    private static final int MAX_PHONE_LENGTH = 30;

    // Reused from Lab 2 - User.java
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile(
                    "^[A-Za-z0-9._%+-]+@[A-Za-z0-9][A-Za-z0-9.-]*\\.[A-Za-z]{2,}$"
            );

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9+() -]+$");

    public static boolean isValidId(int id) {
        return id > 0;
    }

    public static boolean isValidEmail(String email) {
        return email != null
                && email.length() <= MAX_EMAIL_LENGTH
                && EMAIL_PATTERN.matcher(email).matches();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null
                && phone.length() <= MAX_PHONE_LENGTH
                && PHONE_PATTERN.matcher(phone).matches()
                && phone.replaceAll("[^0-9]", "").length() >= 7;
    }
}
