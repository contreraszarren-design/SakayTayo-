package sakaytayo.web;

import sakaytayo.model.Account;
import sakaytayo.model.PassengerProfile;
import sakaytayo.repo.AccountRepository;
import sakaytayo.service.AccountService;
import sakaytayo.util.ApiException;

/** /api/auth/session | register | login | role | logout */
public class AuthHandler extends BaseHandler {
    private final AccountService service;

    public AuthHandler(AccountRepository accounts, AccountService service) {
        super(accounts);
        this.service = service;
    }

    @Override
    protected Object respond(Request req) {
        String action = req.path.length > 0 ? req.path[0] : "";
        switch (action) {
            case "session":
                return accountReply(currentOrNull(req), roleOf(req));
            case "register": {
                PassengerProfile profile = req.body.has("passengerProfile") ? GSON.fromJson(req.body.get("passengerProfile"), PassengerProfile.class) : null;
                Account account = service.register(req.str("fullName"), req.str("email"), req.str("contactNumber"), req.str("password"), req.str("role"), profile);
                return startSession(req, account, req.str("role"));
            }
            case "login": {
                Account account = service.login(req.str("email"), req.str("password"));
                return startSession(req, account, req.str("role").equals("driver") ? "driver" : "passenger");
            }
            case "role": { // "continue as passenger / driver"
                Account account = loggedIn(req);
                String role = req.str("role").equals("driver") ? "driver" : "passenger";
                if (role.equals("passenger")) service.grantPassengerRole(account);
                SessionManager.setRole(req.token(), role);
                return accountReply(account, role);
            }
            case "logout":
                SessionManager.end(req.token());
                return accountReply(null, "passenger");
            default:
                throw notFound();
        }
    }
}
