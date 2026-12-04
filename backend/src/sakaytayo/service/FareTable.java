package sakaytayo.service;

import java.util.Map;
import java.util.TreeMap;
import sakaytayo.model.Ride;
import sakaytayo.model.Vehicle;

/**
 * Per-passenger fares between BSU Alangilan and each stop (same table as sakaytayofare.js).
 * Each stop has {gas fare, diesel fare}. Both directions cost the same.
 */
public class FareTable {
    public static final String HUB = "Batangas State University - Alangilan Campus";
    private static final Map<String, int[]> STOPS = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    static {
        STOPS.put("SM Lipa", new int[]{55, 40});
        STOPS.put("Robinsons Lipa", new int[]{52, 38});
        STOPS.put("Tambo", new int[]{49, 36});
        STOPS.put("Banaybanay", new int[]{41, 30});
        STOPS.put("San Jose (Town Proper)", new int[]{33, 25});
        STOPS.put("Aguila", new int[]{30, 25});
        STOPS.put("Calansayan", new int[]{25, 20});
        STOPS.put("Concepcion", new int[]{25, 20});
        STOPS.put("Mahabang Parang", new int[]{25, 20});
        STOPS.put("Soro Soro", new int[]{25, 20});
        STOPS.put("Balagtas", new int[]{25, 20});
    }

    private static boolean isHub(String place) {
        return HUB.equalsIgnoreCase(place.trim());
    }

    /** Fare in pesos, or null if the stop or the car type is unknown. */
    public static Integer fare(String stop, Vehicle vehicle) {
        int[] fares = stop == null ? null : STOPS.get(stop.trim());
        if (fares == null || vehicle == null) return null;
        return fares[vehicle.fuel().equals("gas") ? 0 : 1]; // POLYMORPHISM: the vehicle tells us its fuel
    }

    /** The driver's end of the trip that is not the campus, or null if the ride is not campus <-> stop. */
    public static String endStop(Ride ride) {
        String stop = isHub(ride.getTo()) ? ride.getFrom() : isHub(ride.getFrom()) ? ride.getTo() : null;
        return stop != null && STOPS.containsKey(stop.trim()) ? stop : null;
    }

    /** A passenger may use any stop that costs no more than the driver's end stop (it is on the way). */
    public static boolean allows(Ride ride, String stop) {
        Vehicle car = Vehicle.of(ride.getCarType());
        Integer mine = fare(stop, car), end = fare(endStop(ride), car);
        return mine != null && end != null && mine <= end;
    }
}
