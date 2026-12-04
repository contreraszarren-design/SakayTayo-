package sakaytayo.web;

import java.util.Map;
import sakaytayo.model.Account;
import sakaytayo.repo.AccountRepository;
import sakaytayo.service.ReservationService;

/**
 * GET  /api/reservations                 what this person is allowed to see
 * POST /api/reservations                 passenger asks for a seat { rideId, stop }
 * POST /api/reservations/{id}/approve    driver approves
 * POST /api/reservations/{id}/decline    driver declines
 * POST /api/reservations/{id}/cancel     passenger cancels, or driver removes the passenger
 */
public class ReservationHandler extends BaseHandler {
    private final ReservationService service;

    public ReservationHandler(AccountRepository accounts, ReservationService service) {
        super(accounts);
        this.service = service;
    }

    @Override
    protected Object respond(Request req) {
        Account account = loggedIn(req);
        if (req.path.length == 0 && req.method.equals("GET")) return service.visibleTo(account);

        if (req.path.length == 0 && req.method.equals("POST")) {
            return Map.of("ok", true, "reservation", service.request(account, req.str("rideId"), req.str("stop")));
        }

        if (req.path.length == 2 && req.method.equals("POST")) {
            String id = req.path[0];
            switch (req.path[1]) {
                case "approve": service.approve(account, id); return Map.of("ok", true);
                case "decline": service.decline(account, id); return Map.of("ok", true);
                case "cancel": service.cancel(account, id); return Map.of("ok", true);
            }
        }
        throw notFound();
    }
}
