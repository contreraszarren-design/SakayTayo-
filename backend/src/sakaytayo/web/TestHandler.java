package sakaytayo.web;

import java.util.ArrayList;
import java.util.List;
import sakaytayo.model.Account;
import sakaytayo.model.DriverProfile;
import sakaytayo.model.PassengerProfile;
import sakaytayo.model.Reservation;
import sakaytayo.model.Ride;
import sakaytayo.model.Vehicle;
import sakaytayo.repo.AccountRepository;
import sakaytayo.repo.Database;
import sakaytayo.repo.ReservationRepository;
import sakaytayo.service.FareTable;
import sakaytayo.service.RideService;
import sakaytayo.service.Seeder;

/**
 * Powers sakaytayotest.html (the page with ready-made test accounts).
 * POST /api/test/signin { which: "driver" | "rider" }   POST /api/test/reset
 * Delete this file (and its line in Main) before a real launch: reset wipes all rides and reservations.
 */
public class TestHandler extends BaseHandler {
    private static final String FROM = "San Jose (Town Proper)";
    private static final String DRIVER_EMAIL = "diego.driver@gmail.com";
    private static final String RIDER_EMAIL = "bianca.rider@gmail.com";

    private final RideService rides;
    private final ReservationRepository reservations;

    public TestHandler(AccountRepository accounts, RideService rides, ReservationRepository reservations) {
        super(accounts);
        this.rides = rides;
        this.reservations = reservations;
    }

    @Override
    protected Object respond(Request req) {
        String action = req.path.length > 0 ? req.path[0] : "";
        if (action.equals("reset")) {
            reset();
            return java.util.Map.of("ok", true);
        }
        if (action.equals("signin")) {
            if (rides.all().stream().noneMatch(r -> r.getId().equals("reg-" + DRIVER_EMAIL))) reset();
            boolean driver = req.str("which").equals("driver");
            Account account = accounts.findByEmail(driver ? DRIVER_EMAIL : RIDER_EMAIL).get();
            return startSession(req, account, driver ? "driver" : "passenger");
        }
        throw notFound();
    }

    private void reset() {
        Account driver = accounts.findByEmail(DRIVER_EMAIL).orElseGet(this::makeDriver);
        Account rider = accounts.findByEmail(RIDER_EMAIL).orElseGet(this::makeRider);

        Database.get().replaceRidesAndReservations(Seeder.sampleRides(), new ArrayList<>());
        rides.syncRegisteredRide(driver);

        // Two past rides for the rider's history, plus one pending request on the test driver's ride.
        Vehicle sedan = Vehicle.of("Sedan");
        List<Reservation> list = new ArrayList<>();
        list.add(new Reservation("r5", rider, FROM, FareTable.fare(FROM, sedan)));
        list.add(new Reservation("r6", rider, "Aguila", FareTable.fare("Aguila", sedan)));
        list.forEach(Reservation::approve);
        list.add(new Reservation("reg-" + DRIVER_EMAIL, rider, FROM, FareTable.fare(FROM, sedan)));
        list.forEach(reservations::add);
    }

    private Account makeDriver() {
        Account a = new Account(DRIVER_EMAIL, "Diego Ramirez", "09171234567", "TestDriver123", "driver");
        DriverProfile profile = GSON.fromJson("{carType:'Sedan',availableSeats:3,licenseNumber:'N01-23-456789',startLocation:'" + FROM + "',"
                + "destinationLocation:'" + FareTable.HUB + "',schedule:{days:'Mon - Fri',startTime:'06:30',endTime:'07:30'},vehicleModel:'Toyota Vios',"
                + "plateNumber:'TDR 123',licenseImageName:'license.jpg',studentIdFileName:'student-id.jpg',licenseExpiry:'2029-12-31',"
                + "emergencyContact:{name:'Rosa Ramirez',phone:'09175550101'}}", DriverProfile.class);
        profile.normalize();
        a.becomeVerifiedDriver(profile);
        accounts.add(a);
        return a;
    }

    private Account makeRider() {
        Account a = new Account(RIDER_EMAIL, "Bianca Santos", "09181234567", "TestRider123", "passenger");
        a.setPassengerProfile(GSON.fromJson("{seatsNeeded:1,pickupPoint:'" + FROM + "',destinationPoint:'" + FareTable.HUB + "',"
                + "route:'" + FROM + " → " + FareTable.HUB + "',schedule:{days:'Mon - Fri',preferredTime:'06:30'},"
                + "emergencyContact:{name:'Elena Santos',phone:'09185550102'}}", PassengerProfile.class));
        accounts.add(a);
        return a;
    }
}
