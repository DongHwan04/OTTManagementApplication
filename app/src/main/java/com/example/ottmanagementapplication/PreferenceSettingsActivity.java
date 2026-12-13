package com.example.ottmanagementapplication;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 사용자가 가입 후에도 선호 장르와 콘텐츠를 확인·수정하는 화면 */
public class PreferenceSettingsActivity extends AppCompatActivity {
    private final List<String> allGenres = Arrays.asList(
            "액션", "SF", "스릴러", "로맨스", "코미디", "드라마", "애니메이션", "판타지", "공포"
    );
    private final Set<String> selectedGenres = new HashSet<>();
    private final Map<Integer, Movie> selectedMovies = new LinkedHashMap<>();
    private LinearLayout genreContainer;
    private LinearLayout movieContainer;
    private TextView selectedCount;
    private int userId;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        userId = UserCurrent.getInstance(this).getUserId();
        if (userId == 0) {
            Toast.makeText(this, "사용자 정보를 확인할 수 없습니다.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        selectedGenres.addAll(WatchedMovieStorage.getPreferredGenres(this, userId));
        for (Movie movie : WatchedMovieStorage.getPreferredMovies(this, userId)) {
            selectedMovies.put(movie.getContentId(), movie);
        }
        buildScreen();
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);

        TextView title = new TextView(this);
        title.setText("내 취향 설정"); title.setTextSize(21); title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.rgb(25,31,40)); title.setPadding(dp(20), dp(20), dp(20), dp(8));
        root.addView(title);
        TextView desc = new TextView(this);
        desc.setText("선호 장르와 좋아하는 콘텐츠를 언제든 변경할 수 있어요.");
        desc.setTextSize(13); desc.setTextColor(Color.rgb(120,130,140));
        desc.setPadding(dp(20), 0, dp(20), dp(12)); root.addView(desc);

        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(8), dp(16), dp(16));
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        addSectionTitle(content, "선호 장르");
        genreContainer = new LinearLayout(this); genreContainer.setOrientation(LinearLayout.VERTICAL);
        content.addView(genreContainer); renderGenres();

        addSectionTitle(content, "선호 콘텐츠");
        selectedCount = new TextView(this); selectedCount.setTextColor(Color.rgb(120,130,140));
        selectedCount.setTextSize(12); content.addView(selectedCount);
        movieContainer = new LinearLayout(this); movieContainer.setOrientation(LinearLayout.VERTICAL);
        content.addView(movieContainer); renderMovies();

        LinearLayout footer = new LinearLayout(this); footer.setPadding(dp(16), dp(10), dp(16), dp(16));
        footer.setGravity(Gravity.CENTER_VERTICAL);
        Button cancel = new Button(this); cancel.setText("취소");
        Button save = new Button(this); save.setText("변경사항 저장");
        footer.addView(cancel, new LinearLayout.LayoutParams(0, dp(50), 1));
        footer.addView(save, new LinearLayout.LayoutParams(0, dp(50), 2));
        root.addView(footer);
        cancel.setOnClickListener(v -> finish());
        save.setOnClickListener(v -> savePreferences());
        setContentView(root);
    }

    private void renderGenres() {
        genreContainer.removeAllViews();
        LinearLayout row = null;
        for (int i = 0; i < allGenres.size(); i++) {
            if (i % 3 == 0) { row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL); genreContainer.addView(row); }
            String genre = allGenres.get(i); boolean checked = selectedGenres.contains(genre);
            TextView chip = chip(genre, checked);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(42), 1f);
            lp.setMargins(dp(3), dp(3), dp(3), dp(3)); row.addView(chip, lp);
            chip.setOnClickListener(v -> { if (!selectedGenres.add(genre)) selectedGenres.remove(genre); renderGenres(); });
        }
    }

    private void renderMovies() {
        movieContainer.removeAllViews();
        selectedCount.setText(selectedMovies.size() + "편 선택됨 · 선택한 콘텐츠는 추천에 반영됩니다.");
        List<Movie> movies = MovieList.getMovies();
        for (Movie movie : movies) {
            boolean checked = selectedMovies.containsKey(movie.getContentId());
            TextView item = new TextView(this);
            item.setText((checked ? "✓  " : "＋  ") + movie.getTitle() + "\n      "
                    + MovieList.getPlatformName(movie.getPlatformId()) + " · " + movie.getGenre()
                    + (movie.getReleaseYear() > 0 ? " · " + movie.getReleaseYear() : ""));
            item.setTextSize(13); item.setTextColor(Color.rgb(35,42,50)); item.setPadding(dp(14), dp(10), dp(14), dp(10));
            item.setBackground(background(checked ? "#F0F3F6" : "#FFFFFF", checked ? "#191F28" : "#E5E8EB"));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.setMargins(0, dp(4), 0, dp(4));
            movieContainer.addView(item, lp);
            item.setOnClickListener(v -> { if (selectedMovies.containsKey(movie.getContentId())) selectedMovies.remove(movie.getContentId()); else selectedMovies.put(movie.getContentId(), movie); renderMovies(); });
        }
    }

    private TextView chip(String text, boolean selected) {
        TextView view = new TextView(this); view.setText(text); view.setGravity(Gravity.CENTER); view.setTextSize(13);
        view.setTypeface(null, selected ? Typeface.BOLD : Typeface.NORMAL);
        view.setTextColor(Color.parseColor(selected ? "#FFFFFF" : "#4E5968"));
        view.setBackground(background(selected ? "#191F28" : "#F2F4F6", selected ? "#191F28" : "#E5E8EB"));
        return view;
    }

    private GradientDrawable background(String fill, String stroke) {
        GradientDrawable d = new GradientDrawable(); d.setColor(Color.parseColor(fill)); d.setCornerRadius(dp(12));
        d.setStroke(dp(1), Color.parseColor(stroke)); return d;
    }
    private void addSectionTitle(LinearLayout parent, String text) {
        TextView label = new TextView(this); label.setText(text); label.setTextSize(16);
        label.setTypeface(null, Typeface.BOLD); label.setTextColor(Color.rgb(25,31,40));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.topMargin = dp(18); lp.bottomMargin = dp(8);
        parent.addView(label, lp);
    }
    private void savePreferences() {
        if (selectedGenres.isEmpty() && selectedMovies.isEmpty()) {
            Toast.makeText(this, "장르 또는 콘텐츠를 하나 이상 선택해주세요.", Toast.LENGTH_SHORT).show(); return;
        }
        WatchedMovieStorage.savePreferredGenres(this, userId, selectedGenres);
        WatchedMovieStorage.savePreferredMovies(this, userId, new ArrayList<>(selectedMovies.values()));
        Toast.makeText(this, "취향 설정이 저장되었습니다. 추천에 반영됩니다.", Toast.LENGTH_SHORT).show();
        setResult(RESULT_OK); finish();
    }
    private int dp(float value) { return Math.round(value * getResources().getDisplayMetrics().density); }
}
