package com.example.ottmanagementapplication;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class InitialPreferenceActivity extends AppCompatActivity {

    private final List<String> allGenres = Arrays.asList(
            "액션", "SF", "스릴러", "로맨스", "코미디", "드라마", "애니메이션", "판타지", "공포"
    );

    private final Set<String> selectedGenres = new HashSet<>();
    private final Map<Integer, Movie> selectedMovies = new LinkedHashMap<>();

    private GridLayout gridGenres;
    private LinearLayout llMovies;
    private TextView tvSelectedCount;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_initial_preference);

        userId = UserCurrent.getInstance(this).getUserId();
        gridGenres = findViewById(R.id.grid_onboarding_genres);
        llMovies = findViewById(R.id.ll_onboarding_movies);
        tvSelectedCount = findViewById(R.id.tv_onboarding_selected_count);

        MaterialButton btnSkip = findViewById(R.id.btn_onboarding_skip);
        MaterialButton btnComplete = findViewById(R.id.btn_onboarding_complete);

        renderGenreGrid();
        renderSampleMovieList();

        btnSkip.setOnClickListener(v -> {
            WatchedMovieStorage.setOnboardingCompleted(this, userId, true);
            goMain();
        });

        btnComplete.setOnClickListener(v -> {
            if (selectedGenres.isEmpty() && selectedMovies.isEmpty()) {
                Toast.makeText(this, "선호 장르 또는 영화를 1개 이상 선택하거나 건너뛰기를 눌러주세요.", Toast.LENGTH_SHORT).show();
                return;
            }
            WatchedMovieStorage.savePreferredGenres(this, userId, selectedGenres);
            WatchedMovieStorage.savePreferredMovies(this, userId,
                    new java.util.ArrayList<>(selectedMovies.values()));
            WatchedMovieStorage.setOnboardingCompleted(this, userId, true);
            goMain();
        });
    }

    private void renderGenreGrid() {
        gridGenres.removeAllViews();
        int marginPx = dpToPx(4);

        for (String genre : allGenres) {
            boolean isSelected = selectedGenres.contains(genre);

            TextView chip = new TextView(this);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = dpToPx(40);
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(marginPx, marginPx, marginPx, marginPx);
            chip.setLayoutParams(params);

            chip.setGravity(Gravity.CENTER);
            chip.setText(genre);
            chip.setTextSize(13.5f);
            chip.setTypeface(Typeface.create(Typeface.DEFAULT, isSelected ? Typeface.BOLD : Typeface.NORMAL));
            chip.setTextColor(isSelected ? Color.WHITE : Color.parseColor("#4E5968"));

            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dpToPx(12));
            bg.setColor(Color.parseColor(isSelected ? "#191F28" : "#F2F4F6"));
            bg.setStroke(dpToPx(1), Color.parseColor(isSelected ? "#191F28" : "#E5E8EB"));
            chip.setBackground(bg);

            chip.setOnClickListener(v -> {
                if (selectedGenres.contains(genre)) {
                    selectedGenres.remove(genre);
                } else {
                    selectedGenres.add(genre);
                }
                renderGenreGrid();
            });

            gridGenres.addView(chip);
        }
    }

    private void renderSampleMovieList() {
        llMovies.removeAllViews();
        // 초기 선호도 화면에는 4개 플랫폼의 콘텐츠가 골고루 노출되도록 플랫폼별 3편씩 구성
        List<Movie> candidates = new java.util.ArrayList<>();
        int[] platformIds = {
                MovieList.PLATFORM_NETFLIX,
                MovieList.PLATFORM_DISNEY_PLUS,
                MovieList.PLATFORM_COUPANG_PLAY,
                MovieList.PLATFORM_WATCHA
        };
        for (int i = 0; i < 3; i++) {
            for (int platformId : platformIds) {
                List<Movie> platformMovies = MovieList.getMoviesByPlatform(platformId);
                if (i < platformMovies.size()) {
                    candidates.add(platformMovies.get(i));
                }
            }
        }
        int limit = candidates.size();

        for (int i = 0; i < limit; i++) {
            Movie movie = candidates.get(i);
            boolean isSelected = selectedMovies.containsKey(movie.getContentId());

            LinearLayout row = new LinearLayout(this);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dpToPx(56)
            );
            if (i > 0) rowParams.topMargin = dpToPx(8);
            row.setLayoutParams(rowParams);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dpToPx(12), 0, dpToPx(14), 0);

            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dpToPx(12));
            bg.setColor(Color.parseColor(isSelected ? "#F2F4F6" : "#FFFFFF"));
            bg.setStroke(dpToPx(1.5f), Color.parseColor(isSelected ? "#191F28" : "#E5E8EB"));
            row.setBackground(bg);

            MaterialCardView iconCard = new MaterialCardView(this);
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dpToPx(34), dpToPx(34));
            iconParams.setMarginEnd(dpToPx(12));
            iconCard.setLayoutParams(iconParams);
            iconCard.setRadius(dpToPx(10));
            iconCard.setCardElevation(0f);

            ImageView iv = new ImageView(this);
            iv.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.MATCH_PARENT
            ));
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            iv.setImageResource(movie.getImageResId());
            iconCard.addView(iv);
            row.addView(iconCard);

            LinearLayout textCol = new LinearLayout(this);
            textCol.setLayoutParams(new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            ));
            textCol.setOrientation(LinearLayout.VERTICAL);

            TextView tvTitle = new TextView(this);
            tvTitle.setText(movie.getTitle());
            tvTitle.setTextColor(Color.parseColor("#191F28"));
            tvTitle.setTextSize(14f);
            tvTitle.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

            TextView tvMeta = new TextView(this);
            tvMeta.setText(MovieList.getPlatformName(movie.getPlatformId())
                    + " · " + movie.getGenre() + " · " + movie.getReleaseYear());
            tvMeta.setTextColor(Color.parseColor("#8B95A1"));
            tvMeta.setTextSize(12f);

            textCol.addView(tvTitle);
            textCol.addView(tvMeta);
            row.addView(textCol);

            TextView tvCheck = new TextView(this);
            tvCheck.setText(isSelected ? "선택됨 ✓" : "선택");
            tvCheck.setTextSize(12.5f);
            tvCheck.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            tvCheck.setTextColor(Color.parseColor(isSelected ? "#191F28" : "#8B95A1"));
            row.addView(tvCheck);

            row.setOnClickListener(v -> {
                if (selectedMovies.containsKey(movie.getContentId())) {
                    selectedMovies.remove(movie.getContentId());
                } else {
                    selectedMovies.put(movie.getContentId(), movie);
                }
                tvSelectedCount.setText(selectedMovies.size() + "편 선택");
                renderSampleMovieList();
            });

            llMovies.addView(row);
        }
    }

    private void goMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private int dpToPx(float dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}
