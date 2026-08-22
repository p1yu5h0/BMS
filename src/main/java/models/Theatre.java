package models;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Theatre {
    private String id;
    private String name;
    private final Map<String, Screen> screens;
    public Theatre(String id, String name) {
        this.id = id;
        this.name = name;
        screens = new ConcurrentHashMap<>();
    }
    public String getTheatreId() {
        return id;
    }
    public String getTheatreName() {
        return name;
    }
    public Map<String, Screen> getScreens() {
        return screens;
    }
}
