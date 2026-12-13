package com.example.ottmanagementapplication;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class WatchedMovieStorage {

    private static final String PREF_NAME = "user_movie_preferences";
    private static final String KEY_ONBOARDING_DONE_PREFIX = "onboarding_done_";
    private static final String KEY_PREFERRED_GENRES_PREFIX = "preferred_genres_";
    private static final String KEY_WATCHED_ENTRIES_PREFIX = "watched_entries_"; // 형식: "contentId:rating"
    private static final String KEY_PREFERRED_MOVIES_PREFIX = "preferred_movies_"; // 쉼표로 구분한 contentId 목록

    private WatchedMovieStorage() {
    }

    private static SharedPreferences getPrefs(@NonNull Context context) {
        return context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // 첫 로그인 초기 취향 설정 완료 여부
    public static boolean isOnboardingCompleted(@NonNull Context context, int userId) {
        return getPrefs(context).getBoolean(KEY_ONBOARDING_DONE_PREFIX + userId, false);
    }

    public static void setOnboardingCompleted(@NonNull Context context, int userId, boolean completed) {
        getPrefs(context).edit()
                .putBoolean(KEY_ONBOARDING_DONE_PREFIX + userId, completed)
                .apply();
    }

    // 초기 설정에서 선택한 선호 장르 저장 및 조회
    public static void savePreferredGenres(@NonNull Context context, int userId, @NonNull Set<String> genres) {
        getPrefs(context).edit()
                .putStringSet(KEY_PREFERRED_GENRES_PREFIX + userId, new HashSet<>(genres))
                .apply();
    }

    @NonNull
    public static Set<String> getPreferredGenres(@NonNull Context context, int userId) {
        Set<String> saved = getPrefs(context).getStringSet(KEY_PREFERRED_GENRES_PREFIX + userId, null);
        return saved != null ? new HashSet<>(saved) : new HashSet<>();
    }

    // 초기 선택 및 이후 수정한 선호 콘텐츠를 시청 기록과 분리해 저장
    public static void savePreferredMovies(@NonNull Context context, int userId, @NonNull List<Movie> movies) {
        StringBuilder ids = new StringBuilder();
        for (Movie movie : movies) {
            if (ids.length() > 0) ids.append(",");
            ids.append(movie.getContentId());
        }
        getPrefs(context).edit().putString(KEY_PREFERRED_MOVIES_PREFIX + userId, ids.toString()).apply();
    }

    @NonNull
    public static List<Movie> getPreferredMovies(@NonNull Context context, int userId) {
        SharedPreferences prefs = getPrefs(context);
        String key = KEY_PREFERRED_MOVIES_PREFIX + userId;
        String raw = prefs.getString(key, null);
        List<Movie> result = new ArrayList<>();
        if (raw != null) {
            if (!raw.isEmpty()) {
                for (String token : raw.split(",")) {
                    try {
                        Movie movie = MovieList.getMovieById(Integer.parseInt(token.trim()));
                        if (movie != null) result.add(movie);
                    } catch (NumberFormatException ignored) { }
                }
            }
            return result;
        }
        // 기존 버전 호환: 최초 선택 영화가 시청 기록에 평점 4.5로 저장되어 있던 데이터 복구
        for (Map.Entry<Movie, Float> entry : getWatchedMoviesMap(context, userId).entrySet()) {
            if (Math.abs(entry.getValue() - 4.5f) < 0.001f) result.add(entry.getKey());
        }
        return result;
    }

    // 시청한 영화 추가 (가장 최근 추가한 영화가 맨 앞에 오도록 갱신)
    public static void addWatchedMovie(@NonNull Context context, int userId, @NonNull Movie movie, float rating) {
        Map<Movie, Float> currentMap = getWatchedMoviesMap(context, userId);

        // 동일 contentId가 이미 있으면 제거 후 최신 순서로 재삽입
        Map<Movie, Float> updatedMap = new LinkedHashMap<>();
        updatedMap.put(movie, rating);
        for (Map.Entry<Movie, Float> entry : currentMap.entrySet()) {
            if (entry.getKey().getContentId() != movie.getContentId()) {
                updatedMap.put(entry.getKey(), entry.getValue());
            }
        }

        saveWatchedMoviesMap(context, userId, updatedMap);
        syncWithUserMap(userId, updatedMap);
    }

    // 시청한 영화 + 평점 맵 조회 (MovieRecommender용)
    @NonNull
    public static Map<Movie, Float> getWatchedMoviesMap(@NonNull Context context, int userId) {
        Map<Movie, Float> result = new LinkedHashMap<>();
        String raw = getPrefs(context).getString(KEY_WATCHED_ENTRIES_PREFIX + userId, "");

        if (raw != null && !raw.isEmpty()) {
            String[] tokens = raw.split(",");
            for (String token : tokens) {
                String[] parts = token.split(":");
                if (parts.length == 2) {
                    try {
                        int contentId = Integer.parseInt(parts[0].trim());
                        float rating = Float.parseFloat(parts[1].trim());
                        Movie movie = MovieList.getMovieById(contentId);
                        if (movie != null) {
                            result.put(movie, rating);
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }

        // 저장된 기록이 없고 UserMap에 기존 더미 데이터가 있다면 초기값으로 병합
        if (result.isEmpty()) {
            User user = UserMap.getUserById(userId);
            if (user != null && user.getWatchedMovies() != null && !user.getWatchedMovies().isEmpty()) {
                result.putAll(user.getWatchedMovies());
            }
        }
        return result;
    }

    // 최근 본 영상 리스트 조회 (MainVideoFragment용)
    @NonNull
    public static List<Movie> getRecentMovies(@NonNull Context context, int userId) {
        Map<Movie, Float> watchedMap = getWatchedMoviesMap(context, userId);
        if (!watchedMap.isEmpty()) {
            return new ArrayList<>(watchedMap.keySet());
        }
        User user = UserMap.getUserById(userId);
        if (user != null && user.getRecentMovies() != null) {
            return new ArrayList<>(user.getRecentMovies());
        }
        return new ArrayList<>();
    }

    private static void saveWatchedMoviesMap(@NonNull Context context, int userId, @NonNull Map<Movie, Float> map) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Movie, Float> entry : map.entrySet()) {
            if (sb.length() > 0) sb.append(",");
            sb.append(entry.getKey().getContentId()).append(":").append(entry.getValue());
        }
        getPrefs(context).edit()
                .putString(KEY_WATCHED_ENTRIES_PREFIX + userId, sb.toString())
                .apply();
    }

    private static void syncWithUserMap(int userId, @NonNull Map<Movie, Float> updatedMap) {
        User user = UserMap.getUserById(userId);
        if (user == null) return;

        if (user.getWatchedMovies() != null) {
            user.getWatchedMovies().clear();
            user.getWatchedMovies().putAll(updatedMap);
        }
        if (user.getRecentMovies() != null) {
            user.getRecentMovies().clear();
            user.getRecentMovies().addAll(updatedMap.keySet());
        }
    }
    // 특정 영화(contentId)에 대해 사용자가 저장한 별점 조회 (없으면 null 반환)
    @Nullable
    public static Float getUserRating(@NonNull Context context, int userId, int contentId) {
        Map<Movie, Float> watchedMap = getWatchedMoviesMap(context, userId);
        for (Map.Entry<Movie, Float> entry : watchedMap.entrySet()) {
            if (entry.getKey().getContentId() == contentId) {
                return entry.getValue();
            }
        }
        return null;
    }
}
