package sakaytayo.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import sakaytayo.model.Account;
import sakaytayo.model.DriverProfile;
import sakaytayo.model.Ride;
import sakaytayo.repo.ReservationRepository;
import sakaytayo.repo.RideRepository;
import sakaytayo.util.ApiException;

/** Business rules for rides and their seats. */
public class RideService {
    private final RideRepository rides;
    private final ReservationRepository reservations;

    public RideService(RideRepository rides, ReservationRepository reservations) {
        this.rides = rides;
        this.reservations = reservations;
    }

    public List<Ride> all() { return rides.all(); }

    public Ride get(String id) {
        return rides.find(id).orElseThrow(() -> new ApiException(404, "NO_RIDE", "That ride no longer exists."));
    }

    /** Seats in use: sample passengers (names only) plus approved reservations. */
    public int taken(Ride ride) {
        return ride.bookedCount() + reservations.approvedCount(ride.getId());
    }

    public Ride post(Account driver, String from, String to, String date, String time, int seats) {
        if (driver.getDriverProfile() == null) throw new ApiException(403, "NOT_DRIVER", "Only verified drivers can post rides.");
        List<String> missing = new ArrayList<>();
        if (from.isBlank()) missing.add("departure location");
        if (to.isBlank()) missing.add("destination");
        if (date.isBlank()) missing.add("date");
        if (time.isBlank()) missing.add("time");
        if (seats < 1) missing.add("available seats");
        if (!missing.isEmpty()) throw bad("Please fill in the required fields: " + String.join(", ", missing) + ".");
        if (from.equalsIgnoreCase(to)) throw bad("Departure location and destination should be different.");
        if (seats > Ride.MAX_SEATS) throw bad("A ride can have at most " + Ride.MAX_SEATS + " seats.");

        LocalDate day;
        LocalDateTime departure;
        try {
            day = LocalDate.parse(date);
            departure = LocalDateTime.of(day, LocalTime.parse(time));
        } catch (DateTimeParseException e) {
            throw bad("Please pick a valid date and time.");
        }
        if (day.isBefore(LocalDate.now())) throw bad("Please pick today or a future date.");
        if (!departure.isAfter(LocalDateTime.now())) throw bad("That departure time has already passed. Choose a later time.");
        boolean duplicate = rides.all().stream().anyMatch(r -> driver.getEmail().equals(r.getDriverEmail()) && date.equals(r.getDate()) && time.equals(r.getTime()));
        if (duplicate) throw bad("You already posted a ride at that date and time.");

        Ride ride = new Ride("p" + System.currentTimeMillis(), driver, from, to, date, (int) ChronoUnit.DAYS.between(LocalDate.now(), day), time, seats);
        rides.add(ride);
        return ride;
    }

    /** A verified driver's saved route becomes a ride passengers can find. Created once, car details kept in sync. */
    public void syncRegisteredRide(Account driver) {
        String id = "reg-" + driver.getEmail();
        DriverProfile p = driver.getDriverProfile();
        Ride existing = rides.find(id).orElse(null);
        if (existing != null) {
            existing.copyCarFrom(driver);
        } else {
            int seats = p.getAvailableSeats() > 0 ? Math.min(Ride.MAX_SEATS, p.getAvailableSeats()) : 3;
            String time = p.getSchedule() != null && p.getSchedule().startTime != null ? p.getSchedule().startTime : "07:00";
            rides.add(new Ride(id, driver, p.getStartLocation(), p.getDestinationLocation(), null, 1, time, seats));
        }
        rides.save();
    }

    /** Finds a ride and makes sure it belongs to this driver. */
    public Ride ownRide(Account driver, String id) {
        Ride ride = get(id);
        if (!driver.getEmail().equals(ride.getDriverEmail())) throw new ApiException(403, "NOT_YOUR_RIDE", "That is not your ride.");
        return ride;
    }

    public void changeSeats(Account driver, String id, int delta) {
        Ride ride = ownRide(driver, id);
        ride.changeSeats(delta, taken(ride));
        rides.save();
    }

    public boolean toggleClosed(Account driver, String id) {
        Ride ride = ownRide(driver, id);
        ride.toggleClosed();
        rides.save();
        return ride.isClosed();
    }

    public void removeBooked(Account driver, String id, int index) {
        if (!ownRide(driver, id).removeBooked(index)) throw bad("That passenger is not on this ride.");
        rides.save();
    }

    private ApiException bad(String message) {
        return new ApiException(400, "INVALID", message);
    }
}
