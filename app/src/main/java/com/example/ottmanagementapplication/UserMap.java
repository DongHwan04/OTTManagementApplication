package com.example.ottmanagementapplication;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserMap { // 사용자 데이터 관리 및 더미 데이터
    private static final Map<Integer, User> users = new HashMap<>();

    static {
        User user1 = registerUser(1);
        addWatchedSafely(user1, MovieList.getMovieById(1), 5.0f);
        addWatchedSafely(user1, MovieList.getMovieById(2), 4.5f);

        User user2 = registerUser(2);
        addWatchedSafely(user2, MovieList.getMovieById(5), 2.0f);
        addWatchedSafely(user2, MovieList.getMovieById(4), 4.0f);
    }

    private static void addWatchedSafely(User user, Movie movie, float rating) {
        if (user != null && movie != null) {
            user.addWatchedMovie(movie, rating);
        }
    }

    // 사용자 등록. 이미 존재하는 ID라면 기존 사용자 반환.
    public static User registerUser(int userId) {
        if (userId <= 0) {
            throw new IllegalArgumentException("사용자 ID는 1 이상이어야 합니다.");
        }

        User existingUser = users.get(userId);
        if (existingUser != null) {
            return existingUser;
        }

        User newUser = new User(userId);
        users.put(userId, newUser);
        return newUser;
    }

    // ID로 사용자 조회
    public static User getUserById(int userId) {
        return users.get(userId);
    }

    // 사용자 존재 여부 확인
    public static boolean containsUser(int userId) {
        return users.containsKey(userId);
    }

    // 전체 사용자 목록 조회
    public static List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }

    // 사용자 삭제. 삭제한 사용자가 있으면 true 반환
    public static boolean removeUser(int userId) {
        return users.remove(userId) != null;
    }
}