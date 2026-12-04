package sakaytayo.service;

import java.util.ArrayList;
import java.util.List;
import sakaytayo.model.Account;
import sakaytayo.model.Reservation;
import sakaytayo.model.Ride;
import sakaytayo.model.Vehicle;
import sakaytayo.repo.ReservationRepository;
import sakaytayo.util.ApiException;

/** Business rules for seat requests: request, approve, decline, cancel. */
public class ReservationService {
    private final ReservationRepository reservations;
    private final RideService rides;

    public ReservationService(ReservationRepository reservations, RideService rides) {
        this.reservations = reservations;
        this.rides = rides;
    }

    /** Passengers see their own requests, drivers see requests on their rides, everyone sees which seats are taken. */
    public List<Reservation> visibleTo(Account viewer) {
        List<Reservation> result = new ArrayList<>();
        for (Reservation r : reservations.all()) {
            boolean mine = r.getPassenger().equals(viewer.getEmail());
            boolean myRide = viewer.getEmail().equals(rides.get(r.getRideId()).getDriverEmail());
            if (mine || myRide) result.add(r);
            else if (r.isApproved()) result.add(r.withoutEmail());
        }
        return result;
    }

    public Reservation request(Account passenger, String rideId, String stop) {
        Ride ride = rides.get(rideId);
        if (passenger.getEmail().equals(ride.getDriverEmail())) throw bad("You cannot reserve a seat on your own ride.");
        if (ride.daysFromToday() < 0) throw bad("That ride has already left.");
        if (reservations.hasActive(rideId, passenger.getEmail())) throw bad("You already have a request on this ride.");
        if (!ride.hasOpenSeat(rides.taken(ride))) throw new ApiException(409, "NO_SEATS", "Sorry, that ride just filled up.");

        String end = FareTable.endStop(ride);
        if (end != null && !FareTable.allows(ride, stop)) throw bad("That stop is not on this ride.");
        Reservation reservation = new Reservation(rideId, passenger, stop, FareTable.fare(stop, Vehicle.of(ride.getCarType())));
        reservations.add(reservation);
        return reservation;
    }

    public void approve(Account driver, String id) {
        Reservation r = get(id);
        Ride ride = rides.ownRide(driver, r.getRideId());
        if (!r.isPending()) throw bad("That request was already answered.");
        if (!ride.hasOpenSeat(rides.taken(ride))) throw new ApiException(409, "NO_SEATS", "No seats left. Add a seat in Manage Seats first.");
        r.approve();
        reservations.save();
    }

    public void decline(Account driver, String id) {
        Reservation r = get(id);
        rides.ownRide(driver, r.getRideId());
        if (!r.isPending()) throw bad("That request was already answered.");
        r.decline();
        reservations.save();
    }

    /** The passenger can cancel their own request, or the driver can remove them. */
    public void cancel(Account actor, String id) {
        Reservation r = get(id);
        boolean isPassenger = r.getPassenger().equals(actor.getEmail());
        boolean isDriver = actor.getEmail().equals(rides.get(r.getRideId()).getDriverEmail());
        if (!isPassenger && !isDriver) throw new ApiException(403, "FORBIDDEN", "That reservation is not yours.");
        if (!r.isActive()) throw bad("That reservation is already closed.");
        r.cancel();
        reservations.save();
    }

    private Reservation get(String id) {
        return reservations.find(id).orElseThrow(() -> new ApiException(404, "NO_RESERVATION", "That reservation no longer exists."));
    }

    private ApiException bad(String message) {
        return new ApiException(400, "INVALID", message);
    }
}
