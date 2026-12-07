package com.example.ottmanagementapplication;

import android.content.Context;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;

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

        Calendar now = Calendar.getInstance();
        Map<String, Long> usage = UsageStatsHelper.getMonthUsage(
                context, now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1);

        //실제 사용시간 갖고와서 효율 계산
        for (SubscriptionItem item : new SubscriptionManager(context).getSubscriptionList()) {
            float usageHours = 20f;
            if (CATEGORY_MUSIC.equals(item.getCategory())) {
                Long millis = usage.get(packageOf(item.getName()));
                usageHours = millis == null ? 0f : millis / 3_600_000f;
            }
            int efficiency = Math.round(item.getMonthlyPrice() / Math.max(usageHours, 1f));

            CACHED_STATS.add(new SubscriptionStatItem(
                    item,
                    R.drawable.ic_watcha,
                    efficiency,
                    new float[]{0f, 0f, 0f, 0f},
                    new float[]{0f, 0f, 0f, 0f},
                    "월간"
            ));
        }
        isInitialized = true;
    }

    private static String packageOf(String name) {
        String n = name.replace(" ", "").toLowerCase();
        if (n.contains("스포티파이") || n.contains("spotify")) return "com.spotify.music";
        if (n.contains("유튜브") || n.contains("youtube")) return "com.google.android.apps.youtube.music";
        if (n.contains("멜론") || n.contains("melon")) return "com.iloen.melon"; // "melon" 추가
        if (n.contains("지니") || n.contains("genie")) return "com.ktmusic.geniemusic";
        if (n.contains("플로") || n.contains("flo")) return "skplanet.musicmate";
        if (n.contains("바이브") || n.contains("vibe")) return "com.naver.vibe";
        return "";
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