import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InMemoryReservationRepository implements ReservationRepository {
    private final Map<String, Reservation> map = new HashMap<>();

    @Override
    public void save(Reservation reservation) {
        map.put(reservation.getConfirmationId(), reservation);
    }

    @Override
    public Reservation findById(String id) {
        return map.get(id);
    }

    @Override
    public void delete(String id) {
        map.remove(id);
    }

    @Override
    public List<Reservation> findAll() {
        return new ArrayList<>(map.values());
    }
}
