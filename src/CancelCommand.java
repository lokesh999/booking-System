public class CancelCommand implements Command {
    private final BookingSystem system;
    private final ReservationRepository reservationRepository;
    private final String confirmationId;
    private Reservation backup;

    public CancelCommand(BookingSystem system, ReservationRepository reservationRepository, String confirmationId) {
        this.system = system;
        this.reservationRepository = reservationRepository;
        this.confirmationId = confirmationId;
    }

    @Override
    public void execute() {
        backup = reservationRepository.findById(confirmationId);
        system.cancelReservation(confirmationId);
        reservationRepository.delete(confirmationId);
    }

    @Override
    public void undo() {
        if (backup != null) {
            // restore to showtime and repository
            system.restoreReservation(backup);
            reservationRepository.save(backup);
        }
    }
}
