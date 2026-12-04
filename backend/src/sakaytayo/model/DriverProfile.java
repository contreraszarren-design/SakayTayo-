package sakaytayo.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** INHERITANCE: a DriverProfile "is a" Profile too, but with vehicle details. */
public class DriverProfile extends Profile {
    private String carType;
    private int availableSeats;
    private String licenseNumber;
    private String startLocation;
    private String destinationLocation;
    private String vehicleModel;
    private String plateNumber;
    private String licenseImageName;
    private String licenseImage;
    private String studentIdFileName;
    private String licenseExpiry;
    private String submittedAt;

    @Override
    public String validate() {
        List<String> missing = new ArrayList<>();
        if (blank(carType)) missing.add("car type");
        if (availableSeats < 1) missing.add("available seats");
        if (blank(licenseNumber)) missing.add("license number");
        if (blank(startLocation)) missing.add("start location");
        if (blank(destinationLocation)) missing.add("destination");
        if (schedule == null || blank(schedule.days) || blank(schedule.startTime) || blank(schedule.endTime)) missing.add("schedule");
        if (blank(vehicleModel)) missing.add("vehicle model");
        if (blank(plateNumber)) missing.add("plate number");
        if (blank(licenseImageName)) missing.add("driver's license image");
        if (blank(licenseExpiry)) missing.add("license expiration date");
        if (blank(studentIdFileName)) missing.add("Student ID / COR");
        checkEmergency(missing);
        if (!missing.isEmpty()) return missingMessage(missing);
        if (startLocation.trim().equalsIgnoreCase(destinationLocation.trim())) return "Start location and destination should be different.";
        if (!compactPlate().matches("[A-Z]{3}\\d{3}")) return "Plate number must have 3 letters and 3 digits (e.g. ABC 123).";
        return emergencyPhoneProblem();
    }

    private String compactPlate() {
        return plateNumber.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
    }

    /** Tidies the plate ("abc123" -> "ABC 123") and stamps the submission time. */
    public void normalize() {
        String p = compactPlate();
        plateNumber = p.substring(0, 3) + " " + p.substring(3);
        route = startLocation + " → " + destinationLocation;
        submittedAt = Instant.now().toString();
    }

    public String getCarType() { return carType; }
    public int getAvailableSeats() { return availableSeats; }
    public String getStartLocation() { return startLocation; }
    public String getDestinationLocation() { return destinationLocation; }
    public String getVehicleModel() { return vehicleModel; }
    public String getPlateNumber() { return plateNumber; }
}
