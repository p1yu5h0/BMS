package models;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Screen {
    private String id;
    private final Map<String, Seat> seats;
    public Screen(String id, Map<String, Seat> seats) {
        this.id = id;
        this.seats = new ConcurrentHashMap<>(seats);
    }
    public String getId() {
        return id;
    }
    public List<Seat> getSeats() {
        return new ArrayList<>(seats.values());
    }
}
