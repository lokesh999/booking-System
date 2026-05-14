import java.util.List;

public interface TheaterRepository {
    void save(Theater theater);
    Theater findById(String id);
    List<Theater> findAll();
    void delete(String id);
}
