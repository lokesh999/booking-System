import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ReservationBuilder {
    private String confirmationId;
    private Showtime showtime;
    private List<String> seatIds = new ArrayList<>();
    private double totalPrice;

    public ReservationBuilder withShowtime(Showtime showtime) {
        this.showtime = showtime;
        return this;
    }

    public ReservationBuilder withSeats(List<String> seats) {
        this.seatIds = new ArrayList<>(seats);
        return this;
    }

    public ReservationBuilder withTotalPrice(double price) {
        this.totalPrice = price;
        return this;
    }

    public ReservationBuilder withConfirmationId(String id) {
        this.confirmationId = id;
        return this;
    }

    public Reservation build() {
        if (confirmationId == null) confirmationId = UUID.randomUUID().toString();
        return new Reservation(confirmationId, showtime, seatIds, totalPrice);
    }
}
