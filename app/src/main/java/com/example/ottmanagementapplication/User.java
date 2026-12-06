package com.example.ottmanagementapplication;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class User {
    private int userId;
    private Map<Movie, Float> watchedMovies;

    public User(int userId) {
        this.userId = userId;
        this.watchedMovies = new HashMap<>();
    }

    public int getUserId() {
        return userId;
    }

    public Map<Movie, Float> getWatchedMovies() {
        return watchedMovies;
    }

    public void addWatchedMovie(Movie movie, float rating) {
        if (movie != null) {
            this.watchedMovies.put(movie, rating);
        }
    }

    //최근 시청 영화(watchedMovies에서 5개 가져오기)
    public List<Movie> getRecentMovies() {
        List<Movie> recentMovies = new ArrayList<>();
        if (this.watchedMovies == null) {
            return recentMovies;
        }

        for (Movie movie : this.watchedMovies.keySet()) {
            recentMovies.add(movie);
            if (recentMovies.size() >= 5) {
                break;
            }
        }
        return recentMovies;
    }
}
