package com.example.ottmanagementapplication;

import android.content.Context;
import android.content.SharedPreferences;

public class UserCurrent { //현재 유저의 정보 및 상태를 전체에 전달
    private static UserCurrent instance;
    private final SharedPreferences prefs;
    private User userCurrent;

    private UserCurrent(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences("user_session_prefs", Context.MODE_PRIVATE);
        int savedId = prefs.getInt("login_user_id", 0); // 0이면 로그인 안 됨
        if (savedId > 0) {
            this.userCurrent = UserMap.registerUser(savedId);
        }
    }

    public static UserCurrent getInstance(Context context) {
        if (instance == null) {
            instance = new UserCurrent(context);
        }
        return instance;
    }

    public User getCurrentUser() {
        return userCurrent;
    }

    public int getUserId() {
        return userCurrent == null ? 0 : userCurrent.getUserId();
    }

    public void setUserId(int userId) {
        this.userCurrent = UserMap.registerUser(userId);
        prefs.edit().putInt("login_user_id", userId).apply();
    }

    public void logout() {
        this.userCurrent = null;
        prefs.edit().remove("login_user_id").apply();
    }
}