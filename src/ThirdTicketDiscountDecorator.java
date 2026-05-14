import java.util.List;

public class ThirdTicketDiscountDecorator extends DiscountDecorator {
    public ThirdTicketDiscountDecorator(PriceCalculator wrapped) {
        super(wrapped);
    }

    @Override
    public double calculate(Showtime showtime, List<String> seatIds) {
        double base = wrapped.calculate(showtime, seatIds);
        if (showtime == null || seatIds == null) return base;
        if (seatIds.size() >= 3) {
            // 50% off the third ticket
            base -= 0.5 * showtime.getPricePerSeat();
        }
        return base;
    }
}
