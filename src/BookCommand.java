public class BookCommand implements Command {
    private final BookingSystem system;
    private final ReservationRepository reservationRepository;
    private final String showtimeId;
    private final java.util.List<String> seatIds;
    Reservation reservation;

    public BookCommand(BookingSystem system, ReservationRepository reservationRepository, String showtimeId, java.util.List<String> seatIds) {
        this.system = system;
        this.reservationRepository = reservationRepository;
        this.showtimeId = showtimeId;
        this.seatIds = seatIds;
    }

    @Override
    public void execute() {
        this.reservation = system.book(showtimeId, seatIds);
        reservationRepository.save(reservation);
    }

    @Override
    public void undo() {
        if (reservation != null) {
            system.cancelReservation(reservation.getConfirmationId());
            reservationRepository.delete(reservation.getConfirmationId());
        }
    }
}
