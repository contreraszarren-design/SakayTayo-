package sakaytayo.repo;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import sakaytayo.model.Account;
import sakaytayo.model.Reservation;
import sakaytayo.model.Ride;
import sakaytayo.service.Seeder;

/**
 * The "database": three lists saved as one JSON file (data/db.json).
 * Only one Database exists in the whole program (singleton).
 */
public class Database {
    private static final File FILE = new File("data/db.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Database instance;

    List<Account> accounts = new ArrayList<>();
    List<Ride> rides = new ArrayList<>();
    List<Reservation> reservations = new ArrayList<>();

    private Database() { }

    public static synchronized Database get() {
        if (instance == null) instance = load();
        return instance;
    }

    private static Database load() {
        try {
            if (FILE.exists()) return GSON.fromJson(Files.readString(FILE.toPath(), StandardCharsets.UTF_8), Database.class);
        } catch (IOException e) {
            System.out.println("Could not read " + FILE + ", starting fresh.");
        }
        Database db = new Database();
        db.rides.addAll(Seeder.sampleRides()); // first run: fill it with the sample rides
        db.save();
        return db;
    }

    public synchronized void save() {
        try {
            FILE.getParentFile().mkdirs();
            Files.writeString(FILE.toPath(), GSON.toJson(this), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Could not save database", e);
        }
    }

    /** Used by the test page's reset button. */
    public void replaceRidesAndReservations(List<Ride> newRides, List<Reservation> newReservations) {
        rides.clear();
        rides.addAll(newRides);
        reservations.clear();
        reservations.addAll(newReservations);
        save();
    }
}
