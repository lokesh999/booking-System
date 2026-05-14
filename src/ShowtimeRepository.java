import java.util.List;

public interface ShowtimeRepository {
    void save(Showtime showtime);
    Showtime findById(String id);
    List<Showtime> findAll();
    void delete(String id);
}
