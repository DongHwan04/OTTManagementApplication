package com.example.ottmanagementapplication;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class VideoFilterHelper {

    public static final int PLATFORM_ALL = 0;
    public static final String GENRE_ALL = "전체";

    public interface OnFilterChangedListener {
        void onFilterChanged(int selectedPlatformId, @NonNull String selectedGenre);
    }

    private static class PlatformOption {
        final int platformId;
        final String label;
        @DrawableRes
        final int iconResId;

        PlatformOption(int platformId, String label, @DrawableRes int iconResId) {
            this.platformId = platformId;
            this.label = label;
            this.iconResId = iconResId;
        }
    }

    private final Context context;
    private final LinearLayout platformContainer;
    private final LinearLayout genreContainer;
    @Nullable
    private final TextView resetButton;
    private final OnFilterChangedListener listener;

    private int selectedPlatformId = PLATFORM_ALL;
    private String selectedGenre = GENRE_ALL;

    // 구독 서비스를 추가해야 합니다.
    private final List<PlatformOption> platformOptions = Arrays.asList(
            new PlatformOption(PLATFORM_ALL, "전체", 0),
            new PlatformOption(MovieList.PLATFORM_NETFLIX, "Netflix", R.drawable.ic_netflix),
            new PlatformOption(MovieList.PLATFORM_DISNEY_PLUS, "Disney+", R.drawable.ic_disneyplus),
            new PlatformOption(MovieList.PLATFORM_COUPANG_PLAY, "Coupang Play", R.drawable.ic_coupangplay),
            new PlatformOption(MovieList.PLATFORM_WATCHA, "WATCHA", R.drawable.ic_watcha)
    );

    private final List<String> genreOptions = Arrays.asList(
            GENRE_ALL, "액션", "SF", "스릴러", "로맨스", "코미디", "드라마", "애니메이션", "판타지", "공포"
    );

    public VideoFilterHelper(@NonNull Context context,
                             @NonNull LinearLayout platformContainer,
                             @NonNull LinearLayout genreContainer,
                             @Nullable TextView resetButton,
                             @NonNull OnFilterChangedListener listener) {
        this.context = context;
        this.platformContainer = platformContainer;
        this.genreContainer = genreContainer;
        this.resetButton = resetButton;
        this.listener = listener;

        if (this.resetButton != null) {
            this.resetButton.setOnClickListener(v -> resetFilters());
        }

        renderChips();
    }

    public void resetFilters() {
        selectedPlatformId = PLATFORM_ALL;
        selectedGenre = GENRE_ALL;
        renderChips();
        listener.onFilterChanged(selectedPlatformId, selectedGenre);
    }

    /**
     * 현재 선택된 플랫폼 ID 및 장르 조건으로 영화 리스트를 필터링합니다.
     */
    @NonNull
    public List<Movie> filterMovies(@Nullable List<Movie> source) {
        List<Movie> filtered = new ArrayList<>();
        if (source == null) return filtered;

        for (Movie movie : source) {
            boolean matchesPlatform = (selectedPlatformId == PLATFORM_ALL)
                    || (movie.getPlatformId() == selectedPlatformId);
            boolean matchesGenre = GENRE_ALL.equals(selectedGenre)
                    || (movie.getGenre() != null && movie.getGenre().equalsIgnoreCase(selectedGenre));

            if (matchesPlatform && matchesGenre) {
                filtered.add(movie);
            }
        }
        return filtered;
    }

    private void renderChips() {
        renderPlatformChips();
        renderGenreChips();
        updateResetVisibility();
    }

    private void renderPlatformChips() {
        platformContainer.removeAllViews();
        int marginEndPx = dpToPx(8);

        for (int i = 0; i < platformOptions.size(); i++) {
            PlatformOption option = platformOptions.get(i);
            boolean isSelected = (option.platformId == selectedPlatformId);

            LinearLayout chip = new LinearLayout(context);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    dpToPx(34)
            );
            if (i < platformOptions.size() - 1) {
                params.setMarginEnd(marginEndPx);
            }
            chip.setLayoutParams(params);
            chip.setOrientation(LinearLayout.HORIZONTAL);
            chip.setGravity(Gravity.CENTER_VERTICAL);
            chip.setPadding(
                    dpToPx(option.iconResId != 0 ? 8 : 14),
                    0,
                    dpToPx(14),
                    0
            );
            chip.setBackground(createChipBackground(isSelected));
            chip.setClickable(true);
            chip.setFocusable(true);

            // 플랫폼 아이콘 (전체 칩 제외)
            if (option.iconResId != 0) {
                MaterialCardView iconCard = new MaterialCardView(context);
                LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dpToPx(20), dpToPx(20));
                iconParams.setMarginEnd(dpToPx(6));
                iconCard.setLayoutParams(iconParams);
                iconCard.setRadius(dpToPx(10));
                iconCard.setCardElevation(0f);
                iconCard.setStrokeWidth(0);

                ImageView iv = new ImageView(context);
                iv.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.MATCH_PARENT
                ));
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                iv.setImageResource(option.iconResId);
                iconCard.addView(iv);
                chip.addView(iconCard);
            }

            TextView tv = new TextView(context);
            tv.setText(option.label);
            tv.setTextSize(13f);
            tv.setIncludeFontPadding(false);
            tv.setTypeface(Typeface.create(Typeface.DEFAULT, isSelected ? Typeface.BOLD : Typeface.NORMAL));
            tv.setTextColor(isSelected ? Color.WHITE : Color.parseColor("#4E5968"));
            chip.addView(tv);

            chip.setOnClickListener(v -> {
                if (selectedPlatformId != option.platformId) {
                    selectedPlatformId = option.platformId;
                    renderChips();
                    listener.onFilterChanged(selectedPlatformId, selectedGenre);
                }
            });

            platformContainer.addView(chip);
        }
    }

    private void renderGenreChips() {
        genreContainer.removeAllViews();
        int marginEndPx = dpToPx(8);

        for (int i = 0; i < genreOptions.size(); i++) {
            String genre = genreOptions.get(i);
            boolean isSelected = genre.equals(selectedGenre);

            TextView chip = new TextView(context);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    dpToPx(32)
            );
            if (i < genreOptions.size() - 1) {
                params.setMarginEnd(marginEndPx);
            }
            chip.setLayoutParams(params);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dpToPx(13), 0, dpToPx(13), 0);
            chip.setText(genre);
            chip.setTextSize(12.5f);
            chip.setIncludeFontPadding(false);
            chip.setTypeface(Typeface.create(Typeface.DEFAULT, isSelected ? Typeface.BOLD : Typeface.NORMAL));
            chip.setTextColor(isSelected ? Color.WHITE : Color.parseColor("#6B7684"));
            chip.setBackground(createChipBackground(isSelected));
            chip.setClickable(true);
            chip.setFocusable(true);

            chip.setOnClickListener(v -> {
                if (!genre.equals(selectedGenre)) {
                    selectedGenre = genre;
                    renderChips();
                    listener.onFilterChanged(selectedPlatformId, selectedGenre);
                }
            });

            genreContainer.addView(chip);
        }
    }

    private GradientDrawable createChipBackground(boolean isSelected) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(dpToPx(20));
        if (isSelected) {
            drawable.setColor(Color.parseColor("#191F28"));
            drawable.setStroke(dpToPx(1), Color.parseColor("#191F28"));
        } else {
            drawable.setColor(Color.parseColor("#F2F4F6"));
            drawable.setStroke(dpToPx(1), Color.parseColor("#E5E8EB"));
        }
        return drawable;
    }

    private void updateResetVisibility() {
        if (resetButton == null) return;
        boolean hasActiveFilter = (selectedPlatformId != PLATFORM_ALL) || !GENRE_ALL.equals(selectedGenre);
        resetButton.setVisibility(hasActiveFilter ? View.VISIBLE : View.GONE);
    }

    private int dpToPx(int dp) {
        return Math.round(dp * context.getResources().getDisplayMetrics().density);
    }
}