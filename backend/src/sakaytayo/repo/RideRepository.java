package sakaytayo.repo;

import java.util.List;
import sakaytayo.model.Ride;

public class RideRepository extends Repository<Ride> {
    @Override protected List<Ride> items() { return db.rides; }
    @Override protected String idOf(Ride r) { return r.getId(); }
}
