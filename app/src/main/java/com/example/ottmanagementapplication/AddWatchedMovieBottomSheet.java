package com.example.ottmanagementapplication;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AddWatchedMovieBottomSheet extends BottomSheetDialogFragment {

    public interface OnWatchedMovieAddedListener {
        void onWatchedMovieAdded(@NonNull Movie movie, float rating);
    }

    private OnWatchedMovieAddedListener listener;
    private Movie selectedMovie = null;

    public static void show(@NonNull FragmentManager fragmentManager,
                            @NonNull OnWatchedMovieAddedListener listener) {
        AddWatchedMovieBottomSheet sheet = new AddWatchedMovieBottomSheet();
        sheet.listener = listener;
        sheet.show(fragmentManager, "AddWatchedMovieBottomSheet");
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_add_watched_movie, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        EditText etSearch = view.findViewById(R.id.et_search_watched_movie);
        RecyclerView rvMovies = view.findViewById(R.id.rv_select_watched_movies);
        TextView tvSummary = view.findViewById(R.id.tv_selected_movie_summary);
        RatingBar rbRating = view.findViewById(R.id.rb_watched_movie_rating);
        TextView tvRatingValue = view.findViewById(R.id.tv_watched_movie_rating_value);
        MaterialButton btnConfirm = view.findViewById(R.id.btn_confirm_add_watched_movie);

        view.findViewById(R.id.btn_add_movie_sheet_close).setOnClickListener(v -> dismiss());

        List<Movie> allMovies = MovieList.getMovies();
        MovieSelectAdapter selectAdapter = new MovieSelectAdapter(allMovies, movie -> {
            selectedMovie = movie;
            tvSummary.setText(movie.getTitle() + " (" + movie.getGenre() + " · "
                    + MovieList.getPlatformName(movie.getPlatformId()) + ")");
            tvSummary.setTextColor(Color.parseColor("#191F28"));
        });
        rvMovies.setAdapter(selectAdapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                selectAdapter.filter(s != null ? s.toString() : "");
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        rbRating.setOnRatingBarChangeListener((ratingBar, rating, fromUser) -> {
            float safeRating = Math.max(0.5f, rating);
            tvRatingValue.setText(String.format(Locale.KOREA, "내 평점: %.1f / 5.0", safeRating));
        });

        btnConfirm.setOnClickListener(v -> {
            if (selectedMovie == null) {
                Toast.makeText(requireContext(), "시청한 영화를 먼저 선택해 주세요.", Toast.LENGTH_SHORT).show();
                return;
            }
            float rating = Math.max(0.5f, rbRating.getRating());
            int userId = UserCurrent.getInstance(requireContext()).getUserId();
            if (userId == 0) userId = 1;

            WatchedMovieStorage.addWatchedMovie(requireContext(), userId, selectedMovie, rating);
            if (listener != null) {
                listener.onWatchedMovieAdded(selectedMovie, rating);
            }
            Toast.makeText(requireContext(),
                    "'" + selectedMovie.getTitle() + "' 시청 기록이 추가되었습니다.",
                    Toast.LENGTH_SHORT).show();
            dismiss();
        });
    }

    private static class MovieSelectAdapter extends RecyclerView.Adapter<MovieSelectAdapter.Holder> {

        interface OnSelect {
            void onSelect(Movie movie);
        }

        private final List<Movie> origin;
        private final List<Movie> visible = new ArrayList<>();
        private final OnSelect onSelect;
        private int selectedId = -1;

        MovieSelectAdapter(List<Movie> origin, OnSelect onSelect) {
            this.origin = origin;
            this.visible.addAll(origin);
            this.onSelect = onSelect;
        }

        void filter(String query) {
            visible.clear();
            String q = query.trim().toLowerCase(Locale.ROOT);
            for (Movie m : origin) {
                if (q.isEmpty()
                        || m.getTitle().toLowerCase(Locale.ROOT).contains(q)
                        || m.getGenre().toLowerCase(Locale.ROOT).contains(q)) {
                    visible.add(m);
                }
            }
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            float d = parent.getResources().getDisplayMetrics().density;
            LinearLayout row = new LinearLayout(parent.getContext());
            RecyclerView.LayoutParams lp = new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, Math.round(54 * d));
            lp.bottomMargin = Math.round(6 * d);
            row.setLayoutParams(lp);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(Math.round(12 * d), 0, Math.round(14 * d), 0);

            MaterialCardView iconCard = new MaterialCardView(parent.getContext());
            LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(
                    Math.round(32 * d), Math.round(32 * d));
            icLp.setMarginEnd(Math.round(10 * d));
            iconCard.setLayoutParams(icLp);
            iconCard.setRadius(Math.round(9 * d));
            iconCard.setCardElevation(0f);

            ImageView iv = new ImageView(parent.getContext());
            iv.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            iconCard.addView(iv);
            row.addView(iconCard);

            LinearLayout col = new LinearLayout(parent.getContext());
            col.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            col.setOrientation(LinearLayout.VERTICAL);

            TextView tvTitle = new TextView(parent.getContext());
            tvTitle.setTextSize(14f);
            tvTitle.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

            TextView tvSub = new TextView(parent.getContext());
            tvSub.setTextSize(12f);
            tvSub.setTextColor(Color.parseColor("#8B95A1"));

            col.addView(tvTitle);
            col.addView(tvSub);
            row.addView(col);

            TextView tvBadge = new TextView(parent.getContext());
            tvBadge.setTextSize(12f);
            tvBadge.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            row.addView(tvBadge);

            return new Holder(row, iv, tvTitle, tvSub, tvBadge);
        }

        @Override
        public void onBindViewHolder(@NonNull Holder h, int position) {
            Movie m = visible.get(position);
            boolean isSelected = (m.getContentId() == selectedId);
            float d = h.itemView.getResources().getDisplayMetrics().density;

            h.ivIcon.setImageResource(m.getImageResId());
            h.tvTitle.setText(m.getTitle());
            h.tvTitle.setTextColor(Color.parseColor("#191F28"));
            h.tvSub.setText(MovieList.getPlatformName(m.getPlatformId())
                    + " · " + m.getGenre() + " · " + m.getReleaseYear());
            h.tvBadge.setText(isSelected ? "선택됨 ✓" : "선택");
            h.tvBadge.setTextColor(Color.parseColor(isSelected ? "#191F28" : "#8B95A1"));

            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(12 * d);
            bg.setColor(Color.parseColor(isSelected ? "#F2F4F6" : "#FFFFFF"));
            bg.setStroke(Math.round(1.5f * d), Color.parseColor(isSelected ? "#191F28" : "#E5E8EB"));
            h.itemView.setBackground(bg);

            h.itemView.setOnClickListener(v -> {
                selectedId = m.getContentId();
                notifyDataSetChanged();
                onSelect.onSelect(m);
            });
        }

        @Override
        public int getItemCount() {
            return visible.size();
        }

        static class Holder extends RecyclerView.ViewHolder {
            final ImageView ivIcon;
            final TextView tvTitle;
            final TextView tvSub;
            final TextView tvBadge;

            Holder(@NonNull View itemView, ImageView ivIcon, TextView tvTitle, TextView tvSub, TextView tvBadge) {
                super(itemView);
                this.ivIcon = ivIcon;
                this.tvTitle = tvTitle;
                this.tvSub = tvSub;
                this.tvBadge = tvBadge;
            }
        }
    }
}