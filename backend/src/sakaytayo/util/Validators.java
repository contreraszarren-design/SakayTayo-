package sakaytayo.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * POLYMORPHISM: every rule implements the same Validator interface, so checkAccount()
 * can loop over them without caring which rule is which.
 */
public class Validators {

    public interface Validator {
        boolean isValid(String value);
        String message();
    }

    public static class NameValidator implements Validator {
        public boolean isValid(String v) {
            String t = v.trim();
            String[] parts = t.split("\\s+");
            if (t.length() < 3 || parts.length < 2) return false;
            if (!t.matches("[A-Za-z\\u00C0-\\u00FF\\s.'-]+")) return false;
            for (String p : parts) {
                if (p.replaceAll("[^A-Za-z]", "").length() < 2 || looksLikeSpam(p)) return false;
            }
            return true;
        }
        public String message() { return "Please enter your real full name (first and last name)."; }
    }

    public static class EmailValidator implements Validator {
        private static final Pattern FORMAT = Pattern.compile("^([a-z0-9._+-]+)@([a-z0-9-]+(?:\\.[a-z0-9-]+)*)\\.com$");
        public boolean isValid(String v) {
            Matcher m = FORMAT.matcher(v.trim().toLowerCase());
            if (!m.matches()) return false;
            return m.group(1).length() >= 2 && m.group(2).length() >= 2 && !looksLikeSpam(m.group(1)) && !looksLikeSpam(m.group(2));
        }
        public String message() { return "Please enter a valid email address ending in .com (e.g. name@gmail.com)."; }
    }

    public static class PhoneValidator implements Validator {
        public boolean isValid(String v) {
            String digits = v.replaceAll("\\D", "");
            return digits.matches("09\\d{9,}") && !digits.substring(2).matches("(\\d)\\1+");
        }
        public String message() { return "Contact number must start with 09 and have at least 11 digits."; }
    }

    public static class PasswordValidator implements Validator {
        private static final List<String> COMMON = List.of("password", "password123", "12345678", "qwertyui", "qwerty123", "abcdefgh");
        public boolean isValid(String v) {
            return v.length() >= 8 && !COMMON.contains(v.toLowerCase()) && !v.matches("(.)\\1{7,}");
        }
        public String message() { return "Password must be at least 8 characters and not a common/spam password."; }
    }

    public static final Validator NAME = new NameValidator();
    public static final Validator EMAIL = new EmailValidator();
    public static final Validator PHONE = new PhoneValidator();
    public static final Validator PASSWORD = new PasswordValidator();

    /** Catches keyboard mashing like "asdf", "aaaa" or "xkcdvr". */
    static boolean looksLikeSpam(String value) {
        String c = value.toLowerCase().replaceAll("[^a-z]", "");
        if (c.length() < 2 || c.matches(".*(.)\\1{3,}.*")) return true;
        for (String mash : new String[]{"asdf", "qwerty", "zxcv", "hjkl", "fdsa", "ytrewq", "abcd"}) {
            if (c.contains(mash)) return true;
        }
        return c.length() >= 6 && !c.matches(".*[aeiou].*");
    }

    /** Checks the four account fields. Returns an error message, or "" when everything is fine. */
    public static String checkAccount(String name, String email, String phone, String password, boolean needPassword) {
        List<String> missing = new ArrayList<>();
        if (name.isBlank()) missing.add("full name");
        if (email.isBlank()) missing.add("email");
        if (phone.isBlank()) missing.add("contact number");
        if (needPassword && password.isEmpty()) missing.add("password");
        if (!missing.isEmpty()) return "Please fill in the required fields: " + String.join(", ", missing) + ".";

        Validator[] rules = {NAME, EMAIL, PHONE, PASSWORD};
        String[] values = {name, email, phone, password};
        int count = needPassword ? 4 : 3;
        for (int i = 0; i < count; i++) {
            if (!rules[i].isValid(values[i])) return rules[i].message();
        }
        return "";
    }
}
