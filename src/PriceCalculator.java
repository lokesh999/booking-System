import java.util.List;

public interface PriceCalculator {
    double calculate(Showtime showtime, List<String> seatIds);
}
