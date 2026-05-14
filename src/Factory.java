import java.time.LocalDateTime;

public final class Factory {
    private Factory() {}

    public static Theater createTheater(String id, String name, String city) {
        return new Theater(id, name, city);
    }

    public static Showtime createShowtime(String id, Theater theater, Movie movie, LocalDateTime datetime, String screenLabel, double pricePerSeat) {
        return new Showtime(id, theater, movie, datetime, screenLabel, pricePerSeat);
    }
}
