package com.example.ottmanagementapplication;

import android.graphics.Color;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class ServiceIconMapper {

    private ServiceIconMapper() {
    }

    /**
     * 구독 등록 화면에서 사용할 기본 서비스 아이콘 목록.
     */
    @NonNull
    public static List<ServiceIconOption> getDefaultOptions() {
        return Arrays.asList(
                new ServiceIconOption("넷플릭스", "영상", R.drawable.ic_netflix, Color.parseColor("#E50914")),
                new ServiceIconOption("디즈니+", "영상", R.drawable.ic_disneyplus, Color.parseColor("#4DD0B1")),
                new ServiceIconOption("쿠팡플레이", "영상", R.drawable.ic_coupangplay, Color.parseColor("#3182F6")),
                new ServiceIconOption("왓챠", "영상", R.drawable.ic_watcha, Color.parseColor("#FF2F6E")),
                new ServiceIconOption("티빙", "영상", R.drawable.ic_tving, Color.parseColor("#FF1744")),
                new ServiceIconOption("웨이브", "영상", R.drawable.ic_wavve, Color.parseColor("#2875E8")),
                new ServiceIconOption("라프텔", "영상", R.drawable.ic_laftel, Color.parseColor("#8E7CC3")),
                new ServiceIconOption("유튜브", "영상", R.drawable.ic_youtube, Color.parseColor("#FF0000")),
                new ServiceIconOption("유튜브 뮤직", "음악", R.drawable.ic_youtubemusic, Color.parseColor("#FF0033")),
                new ServiceIconOption("스포티파이", "음악", R.drawable.ic_spotify_, Color.parseColor("#1DB954")),
                new ServiceIconOption("멜론", "음악", R.drawable.ic_melon, Color.parseColor("#00CD3C")),
                new ServiceIconOption("플로", "음악", R.drawable.ic_flo, Color.parseColor("#6B5CE7")),
                new ServiceIconOption("지니뮤직", "음악", R.drawable.ic_genie, Color.parseColor("#48B84E"))
        );
    }

    /**
     * 서비스 이름에 대응하는 아이콘 리소스를 반환한다.
     * 등록된 서비스가 아니면 기존 동작과의 호환성을 위해 유튜브 아이콘을 반환한다.
     */
    @DrawableRes
    public static int resolveIconResId(@Nullable String serviceName) {
        if (serviceName == null) {
            return R.drawable.ic_youtube;
        }

        String normalizedName = serviceName.trim().toLowerCase(Locale.ROOT)
                .replace(" ", "")
                .replace("-", "")
                .replace("_", "");

        for (ServiceIconOption option : getDefaultOptions()) {
            String optionName = option.getDefaultName().toLowerCase(Locale.ROOT)
                    .replace(" ", "")
                    .replace("-", "")
                    .replace("_", "");

            if (normalizedName.equals(optionName)) {
                return option.getIconResId();
            }
        }

        // 자주 사용되는 영문/별칭도 지원
        if (normalizedName.equals("netflix")) return R.drawable.ic_netflix;
        if (normalizedName.equals("disney+") || normalizedName.equals("disneyplus")) return R.drawable.ic_disneyplus;
        if (normalizedName.equals("coupangplay")) return R.drawable.ic_coupangplay;
        if (normalizedName.equals("watcha")) return R.drawable.ic_watcha;
        if (normalizedName.equals("tving")) return R.drawable.ic_tving;
        if (normalizedName.equals("wavve")) return R.drawable.ic_wavve;
        if (normalizedName.equals("laftel")) return R.drawable.ic_laftel;
        if (normalizedName.equals("youtube")) return R.drawable.ic_youtube;
        if (normalizedName.equals("youtubemusic")) return R.drawable.ic_youtubemusic;
        if (normalizedName.equals("spotify")) return R.drawable.ic_spotify_;
        if (normalizedName.equals("melon")) return R.drawable.ic_melon;
        if (normalizedName.equals("flo")) return R.drawable.ic_flo;
        if (normalizedName.equals("genie") || normalizedName.equals("geniemusic")) return R.drawable.ic_genie;

        return R.drawable.ic_youtube;
    }
}
