package service;

import models.Movie;
import repository.MovieRepository;


public class MovieService {
    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public Movie createMovie(String id, String title, int duration) {
        Movie movie = new Movie(id, title, duration);
        movieRepository.save(movie);
        return movie;
    }

    public Movie getMovie(String id) {
        return movieRepository.get(id);
    }
}
