package com.example.ottmanagementapplication;

import android.content.Context;
import android.content.SharedPreferences;

    public class CurrentUser { //현재 유저의 정보 및 상태를 전체에 전달
        private static CurrentUser instance;
        private final SharedPreferences prefs;
        private User currentUser;

        private CurrentUser(Context context) {
            prefs = context.getApplicationContext()
                    .getSharedPreferences("user_session_prefs", Context.MODE_PRIVATE);
            int savedId = prefs.getInt("user_id", 1);
            this.currentUser = new User(savedId);
        }

        public static CurrentUser getInstance(Context context) {
            if (instance == null) {
                instance = new CurrentUser(context);
            }
            return instance;
        }

        public User getCurrentUser() {
            return currentUser;
        }

        public int getUserId() {
            return currentUser.getUserId();
        }

        public void setUserId(int userId) {
            prefs.edit().putInt("user_id", userId).apply();
            this.currentUser = new User(userId);
        }
    }