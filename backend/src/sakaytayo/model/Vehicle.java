package sakaytayo.model;

/**
 * ABSTRACTION + POLYMORPHISM: every vehicle has a fuel type, but each kind answers differently.
 * The fare table asks vehicle.fuel() and never needs to know which kind of car it is.
 */
public abstract class Vehicle {
    protected final String type;

    protected Vehicle(String type) {
        this.type = type;
    }

    public abstract String fuel(); // "gas" or "diesel"

    public static class GasCar extends Vehicle { // sedan, hatchback
        public GasCar(String type) { super(type); }
        @Override public String fuel() { return "gas"; }
    }

    public static class DieselCar extends Vehicle { // SUV, van, pickup
        public DieselCar(String type) { super(type); }
        @Override public String fuel() { return "diesel"; }
    }

    /** Picks the right subclass from the car type text. Returns null for unknown types. */
    public static Vehicle of(String carType) {
        String t = carType == null ? "" : carType.toLowerCase();
        if (t.matches(".*(sedan|hatch).*")) return new GasCar(carType);
        if (t.matches(".*(suv|crossover|mpv|van|pickup|truck).*")) return new DieselCar(carType);
        return null;
    }
}
