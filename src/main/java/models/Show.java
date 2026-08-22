package models;

import java.util.Date;
import java.util.List;

public class Show {
    private String id;
    private Movie movie;
    private Date startDate;
    private Date endDate;
    private Theatre theatre;
    private Screen screen;

    public Show(String id, Movie movie,  Date startDate, Date endDate, Theatre theatre, Screen screen) {
        this.id = id;
        this.movie = movie;
        this.startDate = startDate;
        this.endDate = endDate;
        this.theatre = theatre;
        this.screen = screen;
    }

    public String getId() {
        return id;
    }
    public Movie getMovie() {
        return movie;
    }
    public Date getStartDate() {
        return startDate;
    }
    public Date getEndDate() {
        return endDate;
    }
    public Theatre getTheatre() {
        return theatre;
    }
    public Screen getScreen() {
        return screen;
    }
    public List<Seat> getSeats() {
        return screen.getSeats();
    }
}
