package sakaytayo.model;

import com.google.gson.annotations.SerializedName;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A ride posted by a driver.
 * ENCAPSULATION: seats can only change through changeSeats(), which keeps the 1..8 rule and
 * never lets the ride drop below the seats already taken.
 */
public class Ride {
    public static final int MAX_SEATS = 8;

    private String id;
    private String driverEmail; // "" for the sample rides (their drivers are not real accounts)
    private String driver;
    private String car;
    private String carType;
    private String plate;
    private String from;
    private String to;
    private String date;        // yyyy-MM-dd for posted rides, null for the "always tomorrow" ones
    @SerializedName("off")      // the front end calls this "off" (days from today)
    private int daysAhead;
    private String time;
    private int seats;
    private List<String> booked = new ArrayList<>(); // sample passengers that are just names
    private boolean closed;

    private Ride() { } // needed by Gson

    /** A ride made by a real, verified driver account. */
    public Ride(String id, Account driver, String from, String to, String date, int daysAhead, String time, int seats) {
        this.id = id;
        this.driverEmail = driver.getEmail();
        this.driver = driver.getFullName();
        this.from = from;
        this.to = to;
        this.date = date;
        this.daysAhead = daysAhead;
        this.time = time;
        this.seats = seats;
        copyCarFrom(driver);
    }

    /** A sample ride, used to fill the database the first time. */
    public Ride(String id, String driver, String car, String carType, String plate, String from, String to,
                int daysAhead, String time, int seats, String... booked) {
        this.id = id;
        this.driverEmail = "";
        this.driver = driver;
        this.car = car;
        this.carType = carType;
        this.plate = plate;
        this.from = from;
        this.to = to;
        this.daysAhead = daysAhead;
        this.time = time;
        this.seats = seats;
        this.booked = new ArrayList<>(Arrays.asList(booked));
    }

    public final void copyCarFrom(Account driver) {
        DriverProfile p = driver.getDriverProfile();
        this.car = p.getVehicleModel() != null ? p.getVehicleModel() : p.getCarType();
        this.carType = p.getCarType();
        this.plate = p.getPlateNumber();
    }

    /** Days from today. Posted rides recompute it from their date so it never goes stale. */
    public int daysFromToday() {
        return date == null ? daysAhead : (int) ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(date));
    }

    public boolean hasOpenSeat(int taken) { return !closed && seats - taken > 0; }

    public void changeSeats(int delta, int taken) {
        seats = Math.min(MAX_SEATS, Math.max(taken, seats + delta));
    }

    public void toggleClosed() { closed = !closed; }

    public boolean removeBooked(int index) {
        if (index < 0 || index >= booked.size()) return false;
        booked.remove(index);
        return true;
    }

    public String getId() { return id; }
    public String getDriverEmail() { return driverEmail; }
    public String getDriver() { return driver; }
    public String getCarType() { return carType; }
    public String getFrom() { return from; }
    public String getTo() { return to; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public int getSeats() { return seats; }
    public int bookedCount() { return booked.size(); }
    public boolean isClosed() { return closed; }
}
