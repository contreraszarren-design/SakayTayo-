package sakaytayo.model;

import com.google.gson.annotations.SerializedName;
import java.util.UUID;

/**
 * A passenger's seat request. Pending -> Approved or Declined (by the driver),
 * Cancelled (by the passenger, or when the driver removes them).
 * ENCAPSULATION: status can only be changed by approve(), decline() and cancel().
 */
public class Reservation {
    public enum Status {
        @SerializedName("Pending") PENDING,
        @SerializedName("Approved") APPROVED,
        @SerializedName("Declined") DECLINED,
        @SerializedName("Cancelled") CANCELLED
    }

    private String id;
    private String rideId;
    private String passenger; // the passenger's email
    private String name;
    private String stop;
    private Integer fare;
    private Status status = Status.PENDING;

    private Reservation() { } // needed by Gson

    public Reservation(String rideId, Account passenger, String stop, Integer fare) {
        this.id = "s" + UUID.randomUUID().toString().substring(0, 8);
        this.rideId = rideId;
        this.passenger = passenger.getEmail();
        this.name = passenger.getFullName();
        this.stop = stop;
        this.fare = fare;
    }

    /** Other people may see that a seat is taken, but not whose email it is. */
    public Reservation withoutEmail() {
        Reservation copy = new Reservation();
        copy.id = id; copy.rideId = rideId; copy.passenger = ""; copy.name = name;
        copy.stop = stop; copy.fare = fare; copy.status = status;
        return copy;
    }

    public boolean isActive() { return status == Status.PENDING || status == Status.APPROVED; }
    public boolean isPending() { return status == Status.PENDING; }
    public boolean isApproved() { return status == Status.APPROVED; }
    public void approve() { status = Status.APPROVED; }
    public void decline() { status = Status.DECLINED; }
    public void cancel() { status = Status.CANCELLED; }

    public String getId() { return id; }
    public String getRideId() { return rideId; }
    public String getPassenger() { return passenger; }
}
