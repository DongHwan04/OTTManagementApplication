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
            Long millis = usage.get(packageOf(item.getName()));
            float usageHours = millis == null ? 0f : millis / 3_600_000f;

            int efficiency = Math.round(item.getMonthlyPrice() / Math.max(usageHours, 1f));

            // 저장해 둔 아이콘 이름으로 이미지 찾기
            int iconResId = findIconResId(context, item.getIconName());

            SubscriptionStatItem stat = new SubscriptionStatItem(
                    item, iconResId, efficiency,
                    new float[]{0f, 0f, 0f, 0f},
                    new float[]{0f, 0f, 0f, 0f},
                    "월간");
            stat.setHasUsage(usageHours > 0f);
            CACHED_STATS.add(stat);
        }
        isInitialized = true;
    }

    private static String packageOf(String name) {
        String n = name.replace(" ", "").toLowerCase();

        // 음악
        if (n.contains("유튜브뮤직") || n.contains("youtubemusic")) return "com.google.android.apps.youtube.music";
        if (n.contains("스포티파이") || n.contains("spotify")) return "com.spotify.music";
        if (n.contains("멜론") || n.contains("melon")) return "com.iloen.melon";
        if (n.contains("지니") || n.contains("genie")) return "com.ktmusic.geniemusic";
        if (n.contains("플로") || n.contains("flo")) return "skplanet.musicmate";
        if (n.contains("바이브") || n.contains("vibe")) return "com.naver.vibe";

        // 영상
        if (n.contains("유튜브") || n.contains("youtube")) return "com.google.android.youtube";
        if (n.contains("넷플릭스") || n.contains("netflix")) return "com.netflix.mediaclient";
        if (n.contains("티빙") || n.contains("tving")) return "net.cj.cjhv.gs.tving";
        if (n.contains("웨이브") || n.contains("wavve")) return "kr.co.captv.pooq";
        if (n.contains("왓챠") || n.contains("watcha")) return "com.frograms.wplay";
        if (n.contains("디즈니") || n.contains("disney")) return "com.disney.disneyplus";
        if (n.contains("라프텔") || n.contains("laftel")) return "laftel.net.laftel";
        if (n.contains("쿠팡") || n.contains("coupang")) return "com.coupang.mobile.play";
        if (n.contains("프라임") || n.contains("prime")) return "com.amazon.avod.thirdpartyclient";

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
    private static int findIconResId(@NonNull Context context, String iconName) {
        for (ServiceIconOption option : ServiceIconMapper.getDefaultOptions()) {
            String name = context.getResources().getResourceEntryName(option.getIconResId());
            if (name.equals(iconName)) {
                return option.getIconResId();
            }
        }
        return R.drawable.ic_watcha; // 못 찾으면 기본 아이콘
    }

    public static void refresh(@NonNull Context context) {
        isInitialized = false;
        ensureInitialized(context);
    }
}