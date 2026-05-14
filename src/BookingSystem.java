import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;

public class BookingSystem {
    private final List<Theater> theaters;
    private final Map<String, Movie> moviesById;
    private final Map<String, List<Showtime>> showtimesByMovieId;
    private final Map<String, Showtime> showtimesById;
    private final Map<String, Reservation> reservationsById;
    private final Set<String> discountedCities = new HashSet<>();
    private final Set<String> discountedTheaters = new HashSet<>();
    private final TheaterRepository theaterRepository;
    private final ShowtimeRepository showtimeRepository;
    private final ReservationRepository reservationRepository;

    public BookingSystem(List<Theater> theaters) {
        // default to in-memory repositories and populate them
        this(new InMemoryTheaterRepository(), new InMemoryShowtimeRepository(), new InMemoryReservationRepository());

        this.theaters.clear();
        if (theaters != null) {
            for (Theater t : theaters) {
                addTheater(t);
            }
        }
    }

    public BookingSystem(TheaterRepository theaterRepository, ShowtimeRepository showtimeRepository, ReservationRepository reservationRepository) {
        this.theaterRepository = theaterRepository;
        this.showtimeRepository = showtimeRepository;
        this.reservationRepository = reservationRepository;

        this.theaters = new ArrayList<>();
        this.moviesById = new HashMap<>();
        this.showtimesByMovieId = new HashMap<>();
        this.showtimesById = new HashMap<>();
        this.reservationsById = new HashMap<>();

        // load initial data from repositories
        for (Theater t : theaterRepository.findAll()) {
            theaters.add(t);
        }
        for (Showtime s : showtimeRepository.findAll()) {
            showtimesById.put(s.getId(), s);
            Movie movie = s.getMovie();
            moviesById.putIfAbsent(movie.getId(), movie);
            showtimesByMovieId.computeIfAbsent(movie.getId(), k -> new ArrayList<>()).add(s);
            // ensure showtime is present in theater
            Theater th = s.getTheater();
            if (!th.getShowtimes().contains(s)) th.getShowtimes().add(s);
            if (!theaters.contains(th)) {
                theaters.add(th);
                theaterRepository.save(th);
            }
        }

        for (Reservation r : reservationRepository.findAll()) {
            reservationsById.put(r.getConfirmationId(), r);
        }
    }
    public void setDiscountedCities(Set<String> cities) {
        discountedCities.clear();
        if (cities != null) {
            discountedCities.addAll(cities);
        }
    }

    public void setDiscountedTheaters(Set<String> theaterIds) {
        discountedTheaters.clear();
        if (theaterIds != null) {
            discountedTheaters.addAll(theaterIds);
        }
    }

    public List<Theater> getTheaters() {
        return new ArrayList<>(theaters);
    }

    public List<Showtime> searchMovies(String title) {
        if (title == null || title.isEmpty()) {
            return new ArrayList<>();
        }

        List<Showtime> results = new ArrayList<>();
        String searchLower = title.toLowerCase();
        LocalDateTime now = LocalDateTime.now();

        for (Movie movie : moviesById.values()) {
            if (movie.getTitle().toLowerCase().contains(searchLower)) {
                List<Showtime> movieShowtimes = showtimesByMovieId.get(movie.getId());
                if (movieShowtimes != null) {
                    for (Showtime showtime : movieShowtimes) {
                        if (showtime.getDatetime().isAfter(now)) {
                            results.add(showtime);
                        }
                    }
                }
            }
        }

        return results;
    }

    public Map<Theater, List<Showtime>> browseTheatersRunningMovieInTown(String movieId, String city, LocalDate date) {
        Map<Theater, List<Showtime>> results = new HashMap<>();
        if (movieId == null || city == null || date == null) {
            return results;
        }

        for (Theater theater : theaters) {
            if (!theater.getCity().equalsIgnoreCase(city)) {
                continue;
            }

            List<Showtime> matches = new ArrayList<>();
            for (Showtime showtime : theater.getShowtimes()) {
                if (showtime.getMovie().getId().equals(movieId) && showtime.getDatetime().toLocalDate().equals(date)) {
                    matches.add(showtime);
                }
            }

            if (!matches.isEmpty()) {
                results.put(theater, matches);
            }
        }

        return results;
    }

    public List<Showtime> getShowtimesAtTheater(Theater theater) {
        if (theater == null) {
            return new ArrayList<>();
        }

        List<Showtime> results = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (Showtime showtime : theater.getShowtimes()) {
            if (showtime.getDatetime().isAfter(now)) {
                results.add(showtime);
            }
        }

        return results;
    }

    public Reservation book(String showtimeId, List<String> seatIds) {
        if (showtimeId == null || seatIds == null || seatIds.isEmpty()) {
            throw new IllegalArgumentException("Invalid booking request");
        }

        Showtime showtime = showtimesById.get(showtimeId);
        if (showtime == null) {
            throw new NoSuchElementException("Showtime not found: " + showtimeId);
        }

        // Use decorator-based pricing strategy
        PriceCalculator calculator = buildPricingForShowtime(showtime);
        double subtotal = calculator.calculate(showtime, seatIds);

        Reservation reservation = new Reservation(
            UUID.randomUUID().toString(),
            showtime,
            seatIds,
            subtotal
        );

        showtime.book(reservation);

        reservationsById.put(reservation.getConfirmationId(), reservation);

        return reservation;
    }

    // `isAfternoon` removed — pricing uses decorator strategy now.

    public void cancelReservation(String confirmationId) {
        if (confirmationId == null || confirmationId.isEmpty()) {
            throw new IllegalArgumentException("Invalid confirmation ID");
        }

        Reservation reservation = reservationsById.get(confirmationId);
        if (reservation == null) {
            throw new NoSuchElementException("Reservation not found: " + confirmationId);
        }

        Showtime showtime = reservation.getShowtime();
        showtime.cancel(reservation);

        reservationsById.remove(confirmationId);
    }

    // Restore a reservation instance into the system (used by command undo/restore flows)
    public void restoreReservation(Reservation reservation) {
        if (reservation == null) return;
        Showtime showtime = reservation.getShowtime();
        showtime.book(reservation);
        reservationsById.put(reservation.getConfirmationId(), reservation);
    }

    private PriceCalculator buildPricingForShowtime(Showtime showtime) {
        PriceCalculator calc = new BasePriceCalculator();
        Theater theater = showtime.getTheater();
        boolean discountsApplicable = discountedCities.contains(theater.getCity()) || discountedTheaters.contains(theater.getId());

        if (discountsApplicable) {
            // apply third-ticket discount first, then afternoon discount
            calc = new ThirdTicketDiscountDecorator(calc);
            calc = new AfternoonDiscountDecorator(calc);
        }

        return calc;
    }

    // Dynamic modifications: add/remove theaters, showtimes, and movies
    public void addTheater(Theater theater) {
        if (theater == null) throw new IllegalArgumentException("theater is null");
        theaters.add(theater);
        // persist
        if (theaterRepository != null) theaterRepository.save(theater);
        // integrate showtimes
        for (Showtime showtime : theater.getShowtimes()) {
            Movie movie = showtime.getMovie();
            moviesById.putIfAbsent(movie.getId(), movie);
            showtimesById.put(showtime.getId(), showtime);
            showtimesByMovieId.computeIfAbsent(movie.getId(), k -> new ArrayList<>()).add(showtime);
        }
    }

    public boolean removeTheater(String theaterId) {
        if (theaterId == null) return false;
        Theater found = null;
        for (Theater t : new ArrayList<>(theaters)) {
            if (t.getId().equals(theaterId)) {
                found = t;
                break;
            }
        }
        if (found == null) return false;

        // remove all showtimes for this theater (and their reservations)
        for (Showtime st : new ArrayList<>(found.getShowtimes())) {
            removeShowtime(st.getId());
        }

        theaters.remove(found);
        if (theaterRepository != null) theaterRepository.delete(theaterId);
        return true;
    }

    public void addShowtime(Showtime showtime) {
        if (showtime == null) throw new IllegalArgumentException("showtime is null");
        Theater theater = showtime.getTheater();
        if (!theaters.contains(theater)) {
            theaters.add(theater);
        }
        theater.getShowtimes().add(showtime);
        showtimesById.put(showtime.getId(), showtime);
        Movie movie = showtime.getMovie();
        moviesById.putIfAbsent(movie.getId(), movie);
        showtimesByMovieId.computeIfAbsent(movie.getId(), k -> new ArrayList<>()).add(showtime);
        if (showtimeRepository != null) showtimeRepository.save(showtime);
    }

    public boolean removeShowtime(String showtimeId) {
        if (showtimeId == null) return false;
        Showtime showtime = showtimesById.get(showtimeId);
        if (showtime == null) return false;

        // cancel any reservations tied to this showtime
        List<String> toCancel = new ArrayList<>();
        for (Reservation r : new ArrayList<>(reservationsById.values())) {
            if (r.getShowtime().getId().equals(showtimeId)) {
                toCancel.add(r.getConfirmationId());
            }
        }
        for (String cid : toCancel) {
            cancelReservation(cid);
        }

        // remove from theater's list
        Showtime toRemove = showtime;
        Theater theater = toRemove.getTheater();
        theater.getShowtimes().removeIf(s -> s.getId().equals(showtimeId));

        // remove from indices
        showtimesById.remove(showtimeId);
        List<Showtime> list = showtimesByMovieId.get(showtime.getMovie().getId());
        if (list != null) {
            list.removeIf(s -> s.getId().equals(showtimeId));
            if (list.isEmpty()) {
                showtimesByMovieId.remove(showtime.getMovie().getId());
                // if no showtimes remain for that movie, we may keep movie entry or remove it — keep it for now
            }
        if (showtimeRepository != null) showtimeRepository.delete(showtimeId);
        }

        return true;
    }

    public void addMovie(Movie movie) {
        if (movie == null) throw new IllegalArgumentException("movie is null");
        moviesById.putIfAbsent(movie.getId(), movie);
        if (theaterRepository != null && showtimeRepository != null && reservationRepository != null) {
            // no direct movie repository — movies are stored as part of showtimes/theaters; keep in-memory only
        }
    }

    public boolean removeMovie(String movieId) {
        if (movieId == null) return false;
        List<Showtime> sts = showtimesByMovieId.get(movieId);
        if (sts != null) {
            for (Showtime st : new ArrayList<>(sts)) {
                removeShowtime(st.getId());
            }
        }
        moviesById.remove(movieId);
        showtimesByMovieId.remove(movieId);
        // no movie repository; showtimes removal handled above
        return true;
    }
}
