package sakaytayo.service;

import java.util.ArrayList;
import java.util.List;
import sakaytayo.model.Ride;

/** The sample rides that fill an empty database (same as the old SEED_RIDES in the front end). */
public class Seeder {
    private static final String BSU = FareTable.HUB;

    public static List<Ride> sampleRides() {
        List<Ride> rides = new ArrayList<>();
        rides.add(new Ride("r1", "Mark Reyes", "Toyota Vios", "Sedan", "ABC 123", "San Jose (Town Proper)", BSU, 1, "06:30", 4, "Ana Cruz"));
        rides.add(new Ride("r2", "Jane Dizon", "Honda City", "Sedan", "XYZ 482", "Aguila", BSU, 1, "07:00", 3, "Leo Garcia", "Kim Perez", "Rey Santos"));
        rides.add(new Ride("r3", "Paolo Mendoza", "Mitsubishi Mirage", "Hatchback", "DEF 906", "SM Lipa", BSU, 2, "06:45", 4));
        rides.add(new Ride("r4", "Carla Villanueva", "Suzuki Ertiga", "MPV / Van", "GHI 357", "San Jose (Town Proper)", BSU, 3, "15:30", 5, "Ben Lim"));
        rides.add(new Ride("r5", "Mark Reyes", "Toyota Vios", "Sedan", "ABC 123", "San Jose (Town Proper)", BSU, -3, "06:30", 4));
        rides.add(new Ride("r6", "Jane Dizon", "Honda City", "Sedan", "XYZ 482", BSU, "Aguila", -6, "16:00", 3, "Kim Perez"));
        return rides;
    }
}
