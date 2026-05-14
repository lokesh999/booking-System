import java.util.ArrayList;
import java.util.List;

public class Reservation {
    private final String confirmationId;
    private final Showtime showtime;
    private final List<String> seatIds;
    private final double totalPrice;

    public Reservation(String confirmationId, Showtime showtime, List<String> seatIds, double totalPrice) {
        this.confirmationId = confirmationId;
        this.showtime = showtime;
        this.seatIds = new ArrayList<>(seatIds);
        this.totalPrice = totalPrice;
    }

    public String getConfirmationId() {
        return confirmationId;
    }

    public Showtime getShowtime() {
        return showtime;
    }

    public List<String> getSeatIds() {
        return new ArrayList<>(seatIds);
    }

    public double getTotalPrice() {
        return totalPrice;
    }
}
