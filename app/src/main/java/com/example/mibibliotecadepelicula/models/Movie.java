package com.example.mibibliotecadepelicula.models;

public class Movie {
    private int id;
    private String title;
    private int year;
    private int genreId;
    private String genreName;
    private double rating;
    private String description;
    private String poster;
    private int userId;

    public Movie(int id, String title, int year, int genreId, String genreName, double rating, String description, String poster, int userId) {
        this.id = id;
        this.title = title;
        this.year = year;
        this.genreId = genreId;
        this.genreName = genreName;
        this.rating = rating;
        this.description = description;
        this.poster = poster;
        this.userId = userId;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public int getYear() { return year; }
    public int getGenreId() { return genreId; }
    public String getGenreName() { return genreName; }
    public double getRating() { return rating; }
    public String getDescription() { return description; }
    public String getPoster() { return poster; }
    public int getUserId() { return userId; }
}
