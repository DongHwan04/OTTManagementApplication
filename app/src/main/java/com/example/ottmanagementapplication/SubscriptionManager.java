package com.example.ottmanagementapplication;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class SubscriptionManager {
    private static final String PREFS = "ott_subscriptions";
    private static final String KEY = "items";
    private static final String KEY_COLOR_INDEX = "color_index";

    private final SharedPreferences prefs;

    public SubscriptionManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // 구독 등록
    public void addSubscription(String name, String category,
                                int monthlyPrice, int paymentDay) {
        JSONArray items = getSubscriptions();
        ColorPallete cp = new ColorPallete();
        int colorIndex = prefs.getInt(KEY_COLOR_INDEX, 0);
        int chartColor = cp.colorAt(colorIndex);

        JSONObject item = new JSONObject();
        try {
            item.put("id", System.currentTimeMillis());
            item.put("name", name);
            item.put("category", category);
            item.put("monthlyPrice", monthlyPrice);
            item.put("paymentDay", paymentDay);
            item.put("mainChartColor", chartColor);
            items.put(item);
            save(items);
            prefs.edit().putInt(KEY_COLOR_INDEX, colorIndex + 1).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    // 전체 구독 목록 조회
    public JSONArray getSubscriptions() {
        String saved = prefs.getString(KEY, "[]");
        try {
            return new JSONArray(saved);
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    // 구독 삭제
    public boolean deleteSubscription(long id) {
        JSONArray items = getSubscriptions();
        JSONArray updated = new JSONArray();
        boolean deleted = false;

        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item == null) continue;

            if (item.optLong("id") == id) {
                deleted = true;
            } else {
                updated.put(item);
            }
        }

        if (deleted) save(updated);
        return deleted;
    }

    private void save(JSONArray items) {
        prefs.edit().putString(KEY, items.toString()).apply();
    }

    //리스트로 JSONArray형태의 구독정보객체 저장
    public List<SubscriptionItem> getSubscriptionList() {
        List <SubscriptionItem> subscriptionItems = new ArrayList<>();
        JSONArray array = getSubscriptions();
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.optJSONObject(i);
            if (obj == null) continue;

            long id = obj.optLong("id");
            String name = obj.optString("name", "");
            String category = obj.optString("category", "");
            int monthlyPrice = obj.optInt("monthlyPrice", 0);
            int paymentDay = obj.optInt("paymentDay", 1);
            int mainChartColor = obj.optInt("mainChartColor", Color.parseColor("#FFFFFF"));

            subscriptionItems.add(new SubscriptionItem(id, name, category, monthlyPrice, paymentDay, mainChartColor));
        }
        return subscriptionItems;
    }

    //각 구독항목의 비용 반환
    public int getItemMonthlyPrice(long id) {
        for (SubscriptionItem item : getSubscriptionList()) {
            if (item.getId() == id) {
                return item.getMonthlyPrice();
            }
        }
        return 0;
    }

    //영화, 음악의 월별 지출 계산
    public int getCategoryMonthlyExpend(String targetCategory) {
        int total = 0;
        List<SubscriptionItem> list = getSubscriptionList();
        for (SubscriptionItem item:list) {
            if (item.getCategory() != null && item.getCategory().equals(targetCategory)) {
                total += item.getMonthlyPrice();
            }
        }
        return total;
    }

    //1. 영화 월별 지출
    public int getVideoMonthlyExpend() {
        return getCategoryMonthlyExpend("영상"); //카테고리 이름에 따라 변경
    }

    //2. 음악 월별 지출
    public int getMusicMonthlyExpend() {
        return getCategoryMonthlyExpend("음악"); //카테고리 이름에 따라 변경
    }
}
