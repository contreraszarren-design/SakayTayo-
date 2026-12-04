package sakaytayo.web;

import java.util.LinkedHashMap;
import java.util.Map;
import sakaytayo.model.Account;
import sakaytayo.repo.AccountRepository;
import sakaytayo.service.RideService;

/**
 * GET  /api/rides                      all rides
 * POST /api/rides                      driver posts a ride
 * POST /api/rides/{id}/seats           driver adds / removes a seat   { delta }
 * POST /api/rides/{id}/toggle          driver closes / reopens the ride
 * POST /api/rides/{id}/remove-booked   driver removes a sample passenger { index }
 */
public class RideHandler extends BaseHandler {
    private final RideService rides;

    public RideHandler(AccountRepository accounts, RideService rides) {
        super(accounts);
        this.rides = rides;
    }

    @Override
    protected Object respond(Request req) {
        Account account = loggedIn(req);
        if (req.path.length == 0 && req.method.equals("GET")) return rides.all();

        if (req.path.length == 0 && req.method.equals("POST")) {
            Object ride = rides.post(account, req.str("from").trim(), req.str("to").trim(), req.str("date"), req.str("time"), req.num("seats"));
            return ok("ride", ride);
        }

        if (req.path.length == 2 && req.method.equals("POST")) {
            String id = req.path[0];
            switch (req.path[1]) {
                case "seats": rides.changeSeats(account, id, req.num("delta")); return ok("ok", true);
                case "toggle": return ok("closed", rides.toggleClosed(account, id));
                case "remove-booked": rides.removeBooked(account, id, req.num("index")); return ok("ok", true);
            }
        }
        throw notFound();
    }

    private Map<String, Object> ok(String key, Object value) {
        Map<String, Object> reply = new LinkedHashMap<>();
        reply.put("ok", true);
        reply.put(key, value);
        return reply;
    }
}
