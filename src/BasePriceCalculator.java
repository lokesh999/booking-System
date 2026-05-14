import java.util.List;

public class BasePriceCalculator implements PriceCalculator {
    @Override
    public double calculate(Showtime showtime, List<String> seatIds) {
        if (showtime == null || seatIds == null) return 0.0;
        return showtime.getPricePerSeat() * seatIds.size();
    }
}
