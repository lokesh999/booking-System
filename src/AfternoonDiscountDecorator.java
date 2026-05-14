import java.util.List;

public class AfternoonDiscountDecorator extends DiscountDecorator {
    public AfternoonDiscountDecorator(PriceCalculator wrapped) {
        super(wrapped);
    }

    @Override
    public double calculate(Showtime showtime, List<String> seatIds) {
        double base = wrapped.calculate(showtime, seatIds);
        if (showtime == null) return base;
        int hour = showtime.getDatetime().getHour();
        if (hour >= 12 && hour < 18) {
            return base * 0.8; // 20% off
        }
        return base;
    }
}
