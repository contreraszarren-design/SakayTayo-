package sakaytayo.web;

import sakaytayo.model.Account;
import sakaytayo.model.DriverProfile;
import sakaytayo.repo.AccountRepository;
import sakaytayo.service.AccountService;
import sakaytayo.service.RideService;

/** PUT /api/account (save profile bits)  |  POST /api/account/verify-driver */
public class AccountHandler extends BaseHandler {
    private final AccountService service;
    private final RideService rides;

    public AccountHandler(AccountRepository accounts, AccountService service, RideService rides) {
        super(accounts);
        this.service = service;
        this.rides = rides;
    }

    @Override
    protected Object respond(Request req) {
        Account account = loggedIn(req);
        if (req.path.length == 0 && req.method.equals("PUT")) {
            service.update(account, req.body);
            return accountReply(account, roleOf(req));
        }
        if (req.path.length == 1 && req.path[0].equals("verify-driver") && req.method.equals("POST")) {
            service.verifyDriver(account, GSON.fromJson(req.body.get("profile"), DriverProfile.class));
            rides.syncRegisteredRide(account);
            SessionManager.setRole(req.token(), "driver");
            return accountReply(account, "driver");
        }
        throw notFound();
    }
}
