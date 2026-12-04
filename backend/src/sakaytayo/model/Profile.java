package sakaytayo.model;

import java.util.List;
import sakaytayo.util.Validators;

/**
 * ABSTRACTION: a Profile is the "idea" of a role's details. We never create a plain Profile,
 * only a PassengerProfile or a DriverProfile. Each one must say how it validates itself.
 */
public abstract class Profile {
    protected String route;
    protected Schedule schedule;
    protected Contact emergencyContact;

    /** Returns an error message, or "" when the profile is fine. */
    public abstract String validate();

    protected static boolean blank(String s) {
        return s == null || s.trim().isEmpty();
    }

    protected static String missingMessage(List<String> missing) {
        return missing.isEmpty() ? "" : "Please fill in the required fields: " + String.join(", ", missing) + ".";
    }

    // Shared by both roles, so it lives in the parent class (INHERITANCE).
    protected void checkEmergency(List<String> missing) {
        if (emergencyContact == null || blank(emergencyContact.name)) missing.add("emergency contact name");
        if (emergencyContact == null || blank(emergencyContact.phone)) missing.add("emergency contact phone");
    }

    protected String emergencyPhoneProblem() {
        return Validators.PHONE.isValid(emergencyContact.phone) ? "" : "Emergency contact number must start with 09 and have at least 11 digits.";
    }

    public Schedule getSchedule() { return schedule; }
}
