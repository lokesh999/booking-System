import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Main {
    public static void main(String[] args) {
        Movie m1 = new Movie("m1", "The Great Escape");
        Movie m2 = new Movie("m2", "Comedy Night");

        Theater t1 = Factory.createTheater("t1", "Downtown Cinema", "Metropolis");

        Showtime s1 = Factory.createShowtime("s1", t1, m1, LocalDateTime.of(LocalDate.now().plusDays(1), LocalTime.of(20, 0)), "Screen 1", 10.0);
        // create an afternoon show for discounts demonstration
        Showtime s2 = Factory.createShowtime("s2", t1, m2, LocalDateTime.of(LocalDate.now(), LocalTime.of(14, 0)), "Screen 2", 12.0);

        t1.getShowtimes().add(s1);
        t1.getShowtimes().add(s2);

        BookingSystem system = new BookingSystem(Arrays.asList(t1));

        // create repositories and command manager for patterns demo
        InMemoryReservationRepository reservationRepo = new InMemoryReservationRepository();
        CommandManager cmdManager = new CommandManager();

        // enable discounts for this city/theatre
        Set<String> cities = new HashSet<>();
        cities.add(t1.getCity());
        system.setDiscountedCities(cities);

        Set<String> tees = new HashSet<>();
        tees.add(t1.getId());
        system.setDiscountedTheaters(tees);

        System.out.println("Search results for 'Great':");
        List<Showtime> results = system.searchMovies("Great");
        for (Showtime s : results) {
            System.out.println(s.getMovie().getTitle() + " at " + s.getDatetime() + " in " + s.getTheater().getName());
        }

        List<String> seats = Arrays.asList("A1", "A2", "A3");
        // Use Command pattern to book
        BookCommand bookCmd = new BookCommand(system, reservationRepo, s1.getId(), seats);
        cmdManager.execute(bookCmd);
        Reservation res = reservationRepo.findById(bookCmd != null ? bookCmd.reservation.getConfirmationId() : "");
        System.out.println("Booked reservation: " + res.getConfirmationId() + " seats: " + res.getSeatIds() + " total: " + res.getTotalPrice());

        try {
            system.book(s1.getId(), Arrays.asList("A1"));
        } catch (Exception e) {
            System.out.println("Expected booking failure: " + e.getMessage());
        }

        System.out.println("Available seats (sample 10): " + s1.getAvailableSeats().subList(0, 10));

        // Cancel via command and undo
        CancelCommand cancelCmd = new CancelCommand(system, reservationRepo, res.getConfirmationId());
        cmdManager.execute(cancelCmd);
        System.out.println("Cancelled reservation: " + res.getConfirmationId());

        // undo cancel
        cmdManager.undoLast();
        System.out.println("Undo cancel: reservation restored: " + reservationRepo.findById(res.getConfirmationId()) != null);

        System.out.println("Available seats after cancel (sample 10): " + s1.getAvailableSeats().subList(0, 10));

        // Browse theatres running m1 in Metropolis for s1's date
        LocalDate target = s1.getDatetime().toLocalDate();
        Map<Theater, List<Showtime>> browse = system.browseTheatersRunningMovieInTown(m1.getId(), t1.getCity(), target);
        System.out.println("Browse results for movie " + m1.getTitle() + " on " + target + ":");
        for (Map.Entry<Theater, List<Showtime>> e : browse.entrySet()) {
            System.out.println("Theatre: " + e.getKey().getName() + " (" + e.getKey().getCity() + ")");
            for (Showtime st : e.getValue()) {
                System.out.println(" - " + st.getDatetime() + " @ " + st.getScreenLabel() + " price: " + st.getPricePerSeat());
            }
        }
    }
}
