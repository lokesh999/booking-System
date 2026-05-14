import java.util.List;

public interface ReservationRepository {
    void save(Reservation reservation);
    Reservation findById(String id);
    void delete(String id);
    List<Reservation> findAll();
}
