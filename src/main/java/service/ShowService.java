package service;

import models.Movie;
import models.Screen;
import models.Show;
import models.Theatre;
import repository.MovieRepository;
import repository.ShowRepository;
import repository.TheatreRepository;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class ShowService {
    private final ShowRepository showRepository;
    private final TheatreRepository theatreRepository;
    private final MovieRepository movieRepository;

    public ShowService(ShowRepository showRepository, TheatreRepository theatreRepository, MovieRepository movieRepository) {
        this.showRepository = showRepository;
        this.theatreRepository = theatreRepository;
        this.movieRepository = movieRepository;
    }

    public Show createShow(String id, Movie movie, Date startDate, Date endDate, Theatre theatre, Screen screen) {
        Show show = new Show(id, movie, startDate, endDate, theatre, screen);
        showRepository.save(show);
        return show;
    }

    public Show getShow(String id) {
        return showRepository.get(id);
    }

    public List<Show> getAllShowsByMovieTitle(String movieTitle) {
        return showRepository.getAll().stream()
                .filter(show -> show.getMovie().getTitle().equalsIgnoreCase(movieTitle))
                .collect(Collectors.toList());
    }
}
