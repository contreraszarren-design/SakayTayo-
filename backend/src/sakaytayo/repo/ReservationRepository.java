package sakaytayo.repo;

import java.util.List;
import sakaytayo.model.Reservation;

public class ReservationRepository extends Repository<Reservation> {
    @Override protected List<Reservation> items() { return db.reservations; }
    @Override protected String idOf(Reservation r) { return r.getId(); }

    /** Only approved reservations take a seat. Pending requests do not hold one. */
    public int approvedCount(String rideId) {
        return (int) items().stream().filter(r -> r.getRideId().equals(rideId) && r.isApproved()).count();
    }

    public boolean hasActive(String rideId, String passengerEmail) {
        return items().stream().anyMatch(r -> r.getRideId().equals(rideId) && r.getPassenger().equals(passengerEmail) && r.isActive());
    }
}
