package com.example.ottmanagementapplication;

import java.util.ArrayList;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.List;
import java.util.Map;

public class User {
    private final int userId;
    private final Map<Movie, Float> watchedMovies;

    public User(int userId) {
        if (userId <= 0) {
            throw new IllegalArgumentException("사용자 ID는 1 이상이어야 합니다.");
        }
        this.userId = userId;
        this.watchedMovies = new HashMap<>();
    }

    public int getUserId() {
        return userId;
    }

    // 기존 추천 기능과의 호환성을 위해 기존 반환 형태 유지.
    public Map<Movie, Float> getWatchedMovies() {
        return watchedMovies;
    }

    // 시청 기록 추가. 이미 기록된 콘텐츠라면 평점 갱신
    public void addWatchedMovie(Movie movie, float rating) {
        validateMovieAndRating(movie, rating);
        watchedMovies.put(movie, rating);
    }

    // 특정 콘텐츠의 시청 여부 확인
    public boolean hasWatchedMovie(Movie movie) {
        return movie != null && watchedMovies.containsKey(movie);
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

    // 특정 콘텐츠의 평점 조회. 기록이 없으면 null 반환
    public Float getWatchedMovieRating(Movie movie) {
        if (movie == null) {
            return null;
        }
        return watchedMovies.get(movie);
    }

    // 기존 기록의 평점 수정. 기록이 없으면 false 반환
    public boolean updateWatchedMovieRating(Movie movie, float rating) {
        validateMovieAndRating(movie, rating);
        if (!watchedMovies.containsKey(movie)) {
            return false;
        }
        watchedMovies.put(movie, rating);
        return true;
    }

    // 특정 콘텐츠의 시청 기록 삭제
    public boolean removeWatchedMovie(Movie movie) {
        return movie != null && watchedMovies.remove(movie) != null;
    }

    // 해당 사용자의 시청 기록 전체 삭제
    public void clearWatchedMovies() {
        watchedMovies.clear();
    }

    // 현재 시청 기록 개수
    public int getWatchedMovieCount() {
        return watchedMovies.size();
    }

    private void validateMovieAndRating(Movie movie, float rating) {
        if (movie == null) {
            throw new IllegalArgumentException("콘텐츠 정보가 필요합니다.");
        }
        if (Float.isNaN(rating) || Float.isInfinite(rating)
                || rating < 0.0f || rating > 5.0f) {
            throw new IllegalArgumentException("평점은 0점 이상 5점 이하여야 합니다.");
        }
    }
}
