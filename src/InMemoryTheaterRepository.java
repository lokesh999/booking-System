import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InMemoryTheaterRepository implements TheaterRepository {
    private final Map<String, Theater> map = new HashMap<>();

    @Override
    public void save(Theater theater) {
        map.put(theater.getId(), theater);
    }

    @Override
    public Theater findById(String id) {
        return map.get(id);
    }

    @Override
    public List<Theater> findAll() {
        return new ArrayList<>(map.values());
    }

    @Override
    public void delete(String id) {
        map.remove(id);
    }
}
