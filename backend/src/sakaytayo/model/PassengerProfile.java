package sakaytayo.model;

import java.util.ArrayList;
import java.util.List;

/** INHERITANCE: a PassengerProfile "is a" Profile. */
public class PassengerProfile extends Profile {
    private int seatsNeeded;
    private String pickupPoint;
    private String destinationPoint;

    // POLYMORPHISM: same method name as DriverProfile.validate(), different rules.
    @Override
    public String validate() {
        List<String> missing = new ArrayList<>();
        if (blank(pickupPoint)) missing.add("pick-up point");
        if (blank(destinationPoint)) missing.add("destination");
        if (seatsNeeded < 1) missing.add("seats needed");
        if (schedule == null || blank(schedule.days) || blank(schedule.preferredTime)) missing.add("preferred schedule");
        checkEmergency(missing);
        if (!missing.isEmpty()) return missingMessage(missing);
        if (pickupPoint.trim().equalsIgnoreCase(destinationPoint.trim())) return "Pick-up point and destination should be different.";
        return emergencyPhoneProblem();
    }
}
