package repository;

import models.Theatre;

import java.util.HashMap;
import java.util.Map;

public class TheatreRepository {
    private final Map<String, Theatre> theatres = new HashMap<>();
    public void save(Theatre theatre) {
        theatres.put(theatre.getTheatreId(),  theatre);
    }
    public Theatre getTheatre(String id) {
        return theatres.get(id);
    }
}
