package org.example.model;

import java.util.List;

// Movie class acts as an object for other classes to display and parse information
public class Movie {
    
    // private fields for each MongoDB field in the document
    private String id;
    private String title;
    private Integer year;
    private List<String> genres;
    private List<String> directors;
    private Double rating;

    // constructor assigns Java fields to given parameters
    public Movie(String id, String title, Integer year, List<String> genres, List<String> directors, Double rating) {
        this.id = id;
        this.title = title;
        this.year = year;
        this.genres = genres;
        this.directors = directors;
        this.rating = rating;
    }

    /*
    ================================
    SETTERS & GETTERS FOR EACH FIELD
    ================================
    */

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Integer getYear() {
        return year;
    }

    public List<String> getGenres() {
        return genres;
    }

    public List<String> getDirectors() {
        return directors;
    }

    public Double getRating() {
        return rating;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public void setGenres(List<String> genres) {
        this.genres = genres;
    }

    public void setDirectors(List<String> directors) {
        this.directors = directors;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

}
