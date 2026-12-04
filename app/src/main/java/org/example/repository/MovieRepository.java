package org.example.repository;

import org.example.model.Movie;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.InsertOneResult;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.bson.types.ObjectId;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.*;
import static com.mongodb.client.model.Filters.*;

public class MovieRepository {
    
    // private fields hold collections
    private final MongoCollection<Document> sampleMovies;
    private final MongoCollection<Document> myMovies;

    // Constructor accesses the database
    public MovieRepository(MongoDatabase database) {

        // fields are assigned specific collection from sample_mflix
        sampleMovies = database.getCollection("movies");
        myMovies = database.getCollection("my_movies");

    }

    // getAllSampleMovies returns the document of each movie in the "movies" collection
    public List<Movie> getAllSampleMovies() {
        List<Movie> movies = new ArrayList<>();

        for(Document document : sampleMovies.find()) {
            movies.add(documentToMovie(document));
        }

        return movies;
    }

    // searchSampleMovies uses parameters to filter and search through the collection's documents
    public List<Movie> searchSampleMovies(String filterType, String searchValue) {
        
        if(searchValue == null || searchValue.isBlank()) {
            throw new IllegalArgumentException("Search value cannot be empty.");
        }

        // trims extra whitespace from search string
        String value = searchValue.trim();

        var filter = switch(filterType) {

            case "Movie Name" -> regex("title", Pattern.quote(value), "i");

            case "Release Year" -> {
                int year;
                try {
                    year = Integer.parseInt(value);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Please enter a valid release year.");
                }
                yield eq("year", year);
            }

            case "Genre" -> regex("genres", Pattern.quote(value), "i");

            case "Director" -> regex("directors", Pattern.quote(value), "i");

            case "Cast Member" -> regex("cast", Pattern.quote(value), "i");

            case "Rating" -> {
                double rating;

                try {
                    rating = Double.parseDouble(value);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Please enter a valid rating.");
                }

                if(rating < 0 || rating > 10) {
                    throw new IllegalArgumentException("Rating must be between 0 and 10");
                }

                yield eq("imdb.rating", rating);
            }

            default -> throw new IllegalArgumentException("Invalid search category.");
        };

        // returns all movies that match the search criteria into an ArrayList for display
        List<Movie> movies = new ArrayList<>();
        for (Document document : sampleMovies.find(filter)) {
            movies.add(documentToMovie(document));
        }

        return movies;
    }

    // returns all movies within the "my_movies" collection
    public List<Movie> getAllMyMovies() {
        List<Movie> movies = new ArrayList<>();

        for (Document document : myMovies.find()) {
            movies.add(documentToMovie(document));
        }

        return movies;
    }

    // backend logic for the Create Button
    public boolean addMovie(Movie movie) {
        Document document = movieToDocument(movie);

        InsertOneResult result = myMovies.insertOne(document);

        return result.wasAcknowledged();
    }

    // backend logic for the Update Button
    public UpdateResult updateMovie(Movie movie) {
        if (!ObjectId.isValid(movie.getId())) {
            throw new IllegalArgumentException("Invalid Movie ID.");
        }

        ObjectId id = new ObjectId(movie.getId());

        Document updatedFields = movieToDocument(movie);
        updatedFields.remove("_id");

        return myMovies.updateOne(
            eq("_id", id), 
            new Document("$set", updatedFields));
    }

    // backend logic for the Delete Button
    public boolean deleteMovie(String id) {
        if (!ObjectId.isValid(id)) {
            throw new IllegalArgumentException("Invalid movie ID.");
        }

        DeleteResult result = myMovies.deleteOne(eq("_id", new ObjectId(id)));

        return result.getDeletedCount() > 0;
    }

    // method receives and parses information from document to a "Movie" object
    private Movie documentToMovie(Document document) {
        String id = document.getObjectId("_id").toHexString();
        String title = document.getString("title");
        Integer year = getIntegerValue(document, "year");
        List<String> genres = getStringList(document, "genres");
        List<String> directors = getStringList(document, "directors");
        Double rating = null;
        

        Object ratingValue = document.get("rating");

        if (ratingValue == null) {
            Document imdb = document.get("imdb", Document.class);

            if (imdb != null) {
                ratingValue = imdb.get("rating");
            }
        }

        if (ratingValue instanceof Number) {
            rating = ((Number) ratingValue).doubleValue();
        }

        return new Movie(id, title, year, genres, directors, rating);
    }

    // method takes "Movie" object as parameter and reformats it to be injected to the MongoDB database
    private Document movieToDocument(Movie movie) {
        Document document = new Document();

        document.append("title", movie.getTitle());
        document.append("year", movie.getYear());
        document.append("genres", movie.getGenres());
        document.append("directors", movie.getDirectors());
        document.append("rating", movie.getRating());

        return document;
    }

    // getIntegerValue parses an integer from a MongoDB document
    private Integer getIntegerValue(Document document, String field) {
        Object value = document.get(field);

        if (value instanceof Number) {
            return ((Number) value).intValue();
        }

        return null;
    }

    // getStringList parses an integer from a MongoDB document
    private List<String> getStringList(Document document, String field) {
        Object value = document.get(field);
        
        List<String> result = new ArrayList<>();

        if (value instanceof List<?>) {
            for (Object item : (List<?>) value) {
                if (item instanceof String) result.add((String) item);
            }
        }
        
        return result;
    }
}
