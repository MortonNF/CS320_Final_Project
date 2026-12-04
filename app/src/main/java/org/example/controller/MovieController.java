package org.example.controller;

import java.util.List;
import org.example.database.MongoDBConnection;
import org.example.model.Movie;
import org.example.repository.MovieRepository;

import com.mongodb.client.result.UpdateResult;

// This class acts as a highway for the classes of this application to communicate with eachother and the database
// but also acts as an input validator between the application and database
public class MovieController implements AutoCloseable {
    
    private final MongoDBConnection connection;
    private final MovieRepository movieRepository;

    // connects database to the MovieRepository class so it can access the collections
    public MovieController() {

        connection = new MongoDBConnection();

        movieRepository = new MovieRepository(connection.getDatabase());
    }

    // returns list of movies in "movies" collection
    public List<Movie> getAllSampleMovies() {
        return movieRepository.getAllSampleMovies();
    }

    // returns list of movies in "my_movies" collection
    public List<Movie> getAllMyMovies() {
        return movieRepository.getAllMyMovies();
    }

    // returns a list of movies that match search criteria and handles errors caused by null or empty entries
    public List<Movie> searchSampleMovies(String filterType, String searchValue) {
        if (filterType == null || filterType.isBlank()) {
            throw new IllegalArgumentException("Please select a search category.");
        }

        if (searchValue == null || searchValue.isBlank()) {
            throw new IllegalArgumentException("Please enter a search value.");
        }

        return movieRepository.searchSampleMovies(filterType, searchValue.trim());
    }

    // makes movie object with parameters and adds it to the collection
    public boolean addMovie(String title, Integer year, List<String> genres, List<String> directors, Double rating) {
        validateMovie(title, year, genres, rating);

        Movie movie = new Movie(null, title.trim(), year, genres, directors, rating);

        return movieRepository.addMovie(movie);
    }

    // Updates a certain movie to the collection
    public UpdateResult updateMovie(Movie movie) {
        if (movie == null) {
            throw new IllegalArgumentException("Movie information cannot be empty.");
        }

        if (movie.getId() == null || movie.getId().isBlank()) {
            throw new IllegalArgumentException("A movie ID is required for updating.");
        }

        validateMovie(movie.getTitle(), movie.getYear(), movie.getGenres(), movie.getRating());

        return movieRepository.updateMovie(movie);
    }

    // takes an id parameter and returns a movie to be deleted from a collection
    public boolean deleteMovie(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Please provide a movie ID.");
        }

        return movieRepository.deleteMovie(id.trim());
    }

    // validates that information in a movie object is correct, else it throws an exception
    private void validateMovie(String title, Integer year, List<String> genres, Double rating) {

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Movie title cannot be empty.");
        }

        if (year == null || year < 1888 || year > 2030) {
            throw new IllegalArgumentException("Please enter a valid movie release year.");
        }

        if (genres == null || genres.isEmpty()) {
            throw new IllegalArgumentException("Please provide at least one movie genre.");
        }

        if (rating != null && (!Double.isFinite(rating) || rating < 0 || rating > 10)) {
            throw new IllegalArgumentException("Movie rating must be between 0 and 10.");
        }
    }

    // connection is terminated when the application ends
    @Override 
    public void close() {
        connection.close();
    }
}
