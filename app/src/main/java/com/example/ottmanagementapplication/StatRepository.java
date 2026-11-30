package com.example.ottmanagementapplication;

import android.content.Context;
import android.graphics.Color;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

public final class StatRepository {

    public static final String CATEGORY_VIDEO = "영상";
    public static final String CATEGORY_MUSIC = "음악";

    private static final List<SubscriptionStatItem> CACHED_STATS = new ArrayList<>();
    private static boolean isInitialized = false;

    private StatRepository() {
    }

    private static void ensureInitialized(@NonNull Context context) {
        if (isInitialized) return;

        CACHED_STATS.clear();

        List<SubscriptionItem> list = new SubscriptionManager(context).getSubscriptionList();
        for (SubscriptionItem item : list) {
            CACHED_STATS.add(new SubscriptionStatItem(
                    item,
                    R.drawable.ic_watcha, //TODO:이미지 받아오기
                    4800, //효율 계산후 저장
                    Color.parseColor("#FF2F6E"), //임의 색통일, 추후에 랜덤 색상 넣기 고려
                    new float[]{0f, 0f, 0f, 0f}, //TODO:monthlyUsageHours
                    new float[]{0f, 0f, 0f, 0f}, //TODO:monthlyEfficiencies
                    "월간" //TODO:JSONArray에서 billingcycle도 받아 저장하기
            ));
        }

        isInitialized = true;
    }

    @NonNull
    public static List<SubscriptionStatItem> getAllStats(@NonNull Context context) {
        ensureInitialized(context);
        return new ArrayList<>(CACHED_STATS);
    }

    @NonNull
    public static List<SubscriptionStatItem> getStatsByCategory(@NonNull Context context,
                                                                @NonNull String category) {
        ensureInitialized(context);
        List<SubscriptionStatItem> filtered = new ArrayList<>();
        for (SubscriptionStatItem item : CACHED_STATS) {
            if (category.equals(item.getCategory())) {
                filtered.add(item);
            }
        }
        return filtered;
    }

    @NonNull
    public static List<SubscriptionStatItem> getMusicStats(@NonNull Context context) {
        return getStatsByCategory(context, CATEGORY_MUSIC);
    }

    @NonNull
    public static float[] getAllEfficiencyDeltas() {
        return new float[]{24f, -36f, -20f, 42f};
    }

    @NonNull
    public static float[] getMusicEfficiencyDeltas() {
        return new float[]{12f, -15f, 18f, 25f};
    }

    public static void addStat(@NonNull Context context, @NonNull SubscriptionStatItem newItem) {
        ensureInitialized(context);
        CACHED_STATS.add(newItem);
    }

    public static void refresh(@NonNull Context context) {
        isInitialized = false;
        ensureInitialized(context);
    }
}