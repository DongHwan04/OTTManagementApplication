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
            int savedId = prefs.getInt("user_id", 1);
            this.userCurrent = new User(savedId);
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
            return userCurrent.getUserId();
        }

        public void setUserId(int userId) {
            prefs.edit().putInt("user_id", userId).apply();
            this.userCurrent = new User(userId);
        }
    }