package com.example.ottmanagementapplication;

import android.graphics.Color;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

public final class DummyStatRepository {

    public static final String CATEGORY_VIDEO = "영상";
    public static final String CATEGORY_MUSIC = "음악";

    private static final List<SubscriptionStatItem> CACHED_STATS = new ArrayList<>();
    private static boolean isInitialized = false;

    private DummyStatRepository() {
    }

    private static void ensureInitialized() {
        if (isInitialized) return;

        CACHED_STATS.clear();

        // [영상] 카테고리 구독 서비스 (월 구독료 / 월별 이용시간 = 시간당 효율 KRW/h)
        CACHED_STATS.add(new SubscriptionStatItem(
                "왓챠", CATEGORY_VIDEO, R.drawable.ic_watcha, 7900, 359,
                Color.parseColor("#FF2F6E"),
                new float[]{18f, 12f, 16f, 22f},
                new float[]{439f, 658f, 494f, 359f},
                "월간", 10
        ));
        CACHED_STATS.add(new SubscriptionStatItem(
                "쿠팡플레이", CATEGORY_VIDEO, R.drawable.ic_coupangplay, 7890, 415,
                Color.parseColor("#3182F6"),
                new float[]{16f, 10f, 14f, 19f},
                new float[]{493f, 789f, 564f, 415f},
                "월간", 8
        ));
        CACHED_STATS.add(new SubscriptionStatItem(
                "디즈니+", CATEGORY_VIDEO, R.drawable.ic_disneyplus, 9900, 471,
                Color.parseColor("#4DD0B1"),
                new float[]{20f, 14f, 15f, 21f},
                new float[]{495f, 707f, 660f, 471f},
                "월간", 12
        ));
        CACHED_STATS.add(new SubscriptionStatItem(
                "라프텔", CATEGORY_VIDEO, R.drawable.ic_laftel, 14900, 828,
                Color.parseColor("#8E7CC3"),
                new float[]{14f, 9f, 12f, 18f},
                new float[]{1064f, 1656f, 1242f, 828f},
                "월간", 3
        ));

        // [음악] 카테고리 구독 서비스
        CACHED_STATS.add(new SubscriptionStatItem(
                "지니뮤직", CATEGORY_MUSIC, R.drawable.ic_genie, 8400, 600,
                Color.parseColor("#48B84E"),
                new float[]{12f, 8f, 11f, 14f},
                new float[]{700f, 1050f, 764f, 600f},
                "월간", 20
        ));
        CACHED_STATS.add(new SubscriptionStatItem(
                "유튜브 뮤직", CATEGORY_MUSIC, R.drawable.ic_youtube, 5900, 268,
                Color.parseColor("#FF5A5F"),
                new float[]{18f, 15f, 19f, 22f},
                new float[]{328f, 393f, 311f, 268f},
                "월간", 12
        ));

        isInitialized = true;
    }

    @NonNull
    public static List<SubscriptionStatItem> getAllStats() {
        ensureInitialized();
        return new ArrayList<>(CACHED_STATS);
    }

    @NonNull
    public static List<SubscriptionStatItem> getStatsByCategory(@NonNull String category) {
        ensureInitialized();
        List<SubscriptionStatItem> filtered = new ArrayList<>();
        for (SubscriptionStatItem item : CACHED_STATS) {
            if (category.equals(item.getCategory())) {
                filtered.add(item);
            }
        }
        return filtered;
    }

    @NonNull
    public static List<SubscriptionStatItem> getMusicStats() {
        return getStatsByCategory(CATEGORY_MUSIC);
    }

    @NonNull
    public static float[] getAllEfficiencyDeltas() {
        return new float[]{24f, -36f, -20f, 42f};
    }

    @NonNull
    public static float[] getMusicEfficiencyDeltas() {
        return new float[]{12f, -15f, 18f, 25f};
    }

    public static void addStat(@NonNull SubscriptionStatItem newItem) {
        ensureInitialized();
        CACHED_STATS.add(newItem);
    }
}