import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InMemoryShowtimeRepository implements ShowtimeRepository {
    private final Map<String, Showtime> map = new HashMap<>();

    @Override
    public void save(Showtime showtime) {
        map.put(showtime.getId(), showtime);
    }

    @Override
    public Showtime findById(String id) {
        return map.get(id);
    }

    @Override
    public List<Showtime> findAll() {
        return new ArrayList<>(map.values());
    }

    @Override
    public void delete(String id) {
        map.remove(id);
    }
}
