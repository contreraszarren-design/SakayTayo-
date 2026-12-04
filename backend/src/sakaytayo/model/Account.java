package sakaytayo.model;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import sakaytayo.util.PasswordHasher;

/**
 * One email = one account. An account can be a passenger, a driver, or both.
 *
 * ENCAPSULATION: all fields are private. The password is never stored or exposed, only its hash,
 * and the only way to test a password is checkPassword().
 */
public class Account {
    private String email;
    private String fullName;
    private String contactNumber;
    private String passwordHash;
    private String salt;
    private List<String> roles = new ArrayList<>();
    private String driverStatus = "not_started"; // not_started | in_progress | verified
    private JsonElement driverDraft;             // half-finished driver form, saved by the front end
    private DriverProfile driverProfile;
    private PassengerProfile passengerProfile;
    private String createdAt = Instant.now().toString();

    private Account() { } // needed by Gson

    public Account(String email, String fullName, String contactNumber, String password, String role) {
        this.email = email.trim().toLowerCase();
        this.fullName = fullName.trim();
        this.contactNumber = contactNumber.replaceAll("\\D", "");
        this.salt = PasswordHasher.newSalt();
        this.passwordHash = PasswordHasher.hash(password, salt);
        this.roles.add(role);
    }

    public boolean checkPassword(String password) {
        return MessageDigest.isEqual(passwordHash.getBytes(), PasswordHasher.hash(password, salt).getBytes());
    }

    /** What we send to the browser: everything except the password hash and salt. */
    public JsonObject publicView() {
        JsonObject json = new Gson().toJsonTree(this).getAsJsonObject();
        json.remove("passwordHash");
        json.remove("salt");
        return json;
    }

    public boolean isVerifiedDriver() { return "verified".equals(driverStatus); }
    public void addRole(String role) { if (!roles.contains(role)) roles.add(role); }

    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
    public String getContactNumber() { return contactNumber; }
    public DriverProfile getDriverProfile() { return driverProfile; }

    public void setFullName(String fullName) { this.fullName = fullName.trim(); }
    public void setContactNumber(String number) { this.contactNumber = number.replaceAll("\\D", ""); }
    public void setDriverDraft(JsonElement draft) { this.driverDraft = draft; }
    public void startDriverApplication() { if (!isVerifiedDriver()) driverStatus = "in_progress"; }
    public void setPassengerProfile(PassengerProfile profile) { this.passengerProfile = profile; }

    public void becomeVerifiedDriver(DriverProfile profile) {
        this.driverProfile = profile;
        this.driverStatus = "verified";
        this.driverDraft = null;
        addRole("driver");
    }
}
