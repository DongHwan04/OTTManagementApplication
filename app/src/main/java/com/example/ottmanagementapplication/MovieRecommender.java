package com.example.ottmanagementapplication;

import android.content.Context;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class MovieRecommender {
    Map<String, Float> ratings = new HashMap<>(); // 유저별로 장르와 평균 평점
    Map<Movie, Float> watchedMovies;
    Set<String> preferredGenres = new HashSet<>();
    List<Movie> movies;

    // Context를 함께 전달받는 생성자 (초기 설정 + 시청 기록 통합 반영)
    public MovieRecommender(@NonNull Context context, int userId) {
        this.watchedMovies = new HashMap<>(WatchedMovieStorage.getWatchedMoviesMap(context, userId));
        for (Movie preferredMovie : WatchedMovieStorage.getPreferredMovies(context, userId)) {
            this.watchedMovies.putIfAbsent(preferredMovie, 4.5f);
        }
        this.preferredGenres = WatchedMovieStorage.getPreferredGenres(context, userId);
        this.movies = MovieList.getMovies();
        checkPreference();
    }

    // 기존 int userId 단독 생성자 호환 유지
    public MovieRecommender(int userId) {
        User user = UserMap.getUserById(userId);
        this.watchedMovies = (user != null && user.getWatchedMovies() != null)
                ? user.getWatchedMovies()
                : new HashMap<>();
        this.movies = MovieList.getMovies();
        checkPreference();
    }

    public void checkPreference() { // 좋아하는 장르 확인 (ratings를 완성하는 과정)
        Map<String, Float> genreScoreSum = new HashMap<>();
        Map<String, Integer> genreCount = new HashMap<>();
        ratings.clear();

        // 1. 첫 로그인 초기 설정에서 선택한 선호 장르 반영 (가중 평점 4.5점)
        if (preferredGenres != null) {
            for (String genre : preferredGenres) {
                genreScoreSum.put(genre, 4.5f);
                genreCount.put(genre, 1);
            }
        }

        // 2. 실제 시청 기록 및 평점 누적 반영
        if (watchedMovies != null) {
            for (Map.Entry<Movie, Float> watchedMovie : watchedMovies.entrySet()) {
                String genre = watchedMovie.getKey().getGenre();
                float rating = watchedMovie.getValue();

                genreScoreSum.put(genre, genreScoreSum.getOrDefault(genre, 0f) + rating);
                genreCount.put(genre, genreCount.getOrDefault(genre, 0) + 1);
            }
        }

        for (String genre : genreScoreSum.keySet()) {
            float sum = genreScoreSum.get(genre);
            int count = genreCount.get(genre);
            ratings.put(genre, sum / count);
        }
    }

    public List<String> getTopGenres() { // 상위 3개의 선호 장르 추출
        if (ratings.isEmpty()) {
            return new ArrayList<>();
        }
        return ratings.entrySet().stream()
                .sorted(Map.Entry.<String, Float>comparingByValue().reversed())
                .limit(3)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    public List<Movie> recommend() { // 추출한 3개의 장르 바탕으로 영화 추천
        List<Movie> recommendedMovies = new ArrayList<>();
        if (movies == null || movies.isEmpty()) {
            return recommendedMovies;
        }

        Set<Integer> watchedIds = new HashSet<>();
        if (watchedMovies != null) {
            for (Movie m : watchedMovies.keySet()) {
                watchedIds.add(m.getContentId());
            }
        }

        // 초기 설정도 없고 시청 기록도 없는 경우 기본 상위 5개 반환
        if (ratings.isEmpty() && watchedIds.isEmpty()) {
            int limit = Math.min(5, movies.size());
            for (int i = 0; i < limit; i++) {
                recommendedMovies.add(movies.get(i));
            }
            return recommendedMovies;
        }

        List<String> topGenres = getTopGenres();
        for (Movie movie : movies) {
            if (topGenres.contains(movie.getGenre()) && !watchedIds.contains(movie.getContentId())) {
                recommendedMovies.add(movie);
                if (recommendedMovies.size() >= 5) {
                    break;
                }
            }
        }

        // 선호 장르만으로 5개가 채워지지 않은 경우 미시청 영화로 보충
        if (recommendedMovies.size() < 5) {
            for (Movie movie : movies) {
                if (!watchedIds.contains(movie.getContentId()) && !recommendedMovies.contains(movie)) {
                    recommendedMovies.add(movie);
                    if (recommendedMovies.size() >= 5) {
                        break;
                    }
                }
            }
        }
        return recommendedMovies;
    }
}
