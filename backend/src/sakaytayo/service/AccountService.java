package sakaytayo.service;

import com.google.gson.JsonObject;
import sakaytayo.model.Account;
import sakaytayo.model.DriverProfile;
import sakaytayo.model.PassengerProfile;
import sakaytayo.repo.AccountRepository;
import sakaytayo.util.ApiException;
import sakaytayo.util.Validators;

/** Business rules for accounts: sign up, log in, update, become a verified driver. */
public class AccountService {
    private final AccountRepository accounts;

    public AccountService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    public Account register(String fullName, String email, String phone, String password, String role, PassengerProfile profile) {
        if (!role.equals("passenger") && !role.equals("driver")) throw invalid("Role must be passenger or driver.");
        String problem = Validators.checkAccount(fullName, email, phone, password, true);
        if (profile != null && problem.isEmpty()) problem = profile.validate();
        if (!problem.isEmpty()) throw invalid(problem);
        if (accounts.findByEmail(email).isPresent()) throw new ApiException(409, "EMAIL_TAKEN", "That email is already registered.");

        Account account = new Account(email, fullName, phone, password, role);
        account.setPassengerProfile(profile);
        accounts.add(account);
        return account;
    }

    public Account login(String email, String password) {
        if (email.isBlank() || password.isEmpty()) throw new ApiException(400, "MISSING", "Please fill in your email and password.");
        Account account = accounts.findByEmail(email).orElseThrow(() -> new ApiException(404, "NO_ACCOUNT", "No account with that email."));
        if (!account.checkPassword(password)) throw new ApiException(401, "WRONG_PASSWORD", "Wrong password.");
        return account;
    }

    /** Name / number changes, the saved driver form draft, and "I started the driver application". */
    public void update(Account account, JsonObject body) {
        String name = body.has("fullName") ? body.get("fullName").getAsString() : account.getFullName();
        String phone = body.has("contactNumber") ? body.get("contactNumber").getAsString() : account.getContactNumber();
        if (!Validators.NAME.isValid(name)) throw invalid(Validators.NAME.message());
        if (!Validators.PHONE.isValid(phone)) throw invalid(Validators.PHONE.message());
        account.setFullName(name);
        account.setContactNumber(phone);
        if (body.has("driverDraft") && !account.isVerifiedDriver()) account.setDriverDraft(body.get("driverDraft")); // a late autosave must not undo verification
        if (body.has("startDriver")) account.startDriverApplication();
        accounts.save();
    }

    public void verifyDriver(Account account, DriverProfile profile) {
        if (profile == null) throw invalid("Please complete the driver details first.");
        String problem = profile.validate();
        if (!problem.isEmpty()) throw invalid(problem);
        profile.normalize();
        account.becomeVerifiedDriver(profile);
        accounts.save();
    }

    public void grantPassengerRole(Account account) {
        account.addRole("passenger"); // any account can reserve seats
        accounts.save();
    }

    private ApiException invalid(String message) {
        return new ApiException(400, "INVALID", message);
    }
}
