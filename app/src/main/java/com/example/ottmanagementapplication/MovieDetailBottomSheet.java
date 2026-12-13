package com.example.ottmanagementapplication;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.Locale;
import java.util.Map;

public class MovieDetailBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_CONTENT_ID = "arg_content_id";
    private static final String ARG_TITLE = "arg_title";
    private static final String ARG_PLATFORM_ID = "arg_platform_id";
    private static final String ARG_GENRE = "arg_genre";
    private static final String ARG_DESCRIPTION = "arg_description";
    private static final String ARG_POPULARITY = "arg_popularity";
    private static final String ARG_IMAGE_RES_ID = "arg_image_res_id";
    private static final String ARG_RELEASE_YEAR = "arg_release_year";
    private static final String ARG_USER_RATING = "arg_user_rating";

    // 기존 호출부 호환 (추천 콘텐츠 / 커뮤니티 언급 TOP 등)
    public static void show(@NonNull FragmentManager fragmentManager, @NonNull Movie movie) {
        show(fragmentManager, movie, null);
    }

    // 내 시청기록에서 클릭 시 내가 저장한 별점(userRating)을 함께 전달
    public static void show(@NonNull FragmentManager fragmentManager,
                            @NonNull Movie movie,
                            @Nullable Float userRating) {
        MovieDetailBottomSheet sheet = new MovieDetailBottomSheet();
        Bundle args = new Bundle();
        args.putInt(ARG_CONTENT_ID, movie.getContentId());
        args.putString(ARG_TITLE, movie.getTitle());
        args.putInt(ARG_PLATFORM_ID, movie.getPlatformId());
        args.putString(ARG_GENRE, movie.getGenre());
        args.putString(ARG_DESCRIPTION, movie.getDescription());
        args.putFloat(ARG_POPULARITY, movie.getPopularity());
        args.putInt(ARG_IMAGE_RES_ID, movie.getImageResId());
        args.putInt(ARG_RELEASE_YEAR, movie.getReleaseYear());
        if (userRating != null) {
            args.putFloat(ARG_USER_RATING, userRating);
        }
        sheet.setArguments(args);
        sheet.show(fragmentManager, "MovieDetailBottomSheet");
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_movie_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Bundle args = getArguments();
        if (args == null) {
            dismiss();
            return;
        }

        Movie baseMovie = new Movie(
                args.getInt(ARG_CONTENT_ID),
                args.getString(ARG_TITLE, ""),
                args.getInt(ARG_PLATFORM_ID),
                args.getString(ARG_GENRE, ""),
                args.getString(ARG_DESCRIPTION, "설명이 등록되지 않은 콘텐츠입니다."),
                args.getFloat(ARG_POPULARITY, 0f),
                args.getInt(ARG_IMAGE_RES_ID, R.drawable.ic_youtube),
                args.getInt(ARG_RELEASE_YEAR, 0)
        );
        final Float userRating = args.containsKey(ARG_USER_RATING)
                ? args.getFloat(ARG_USER_RATING)
                : null;

        ImageView ivPlatformIcon = view.findViewById(R.id.iv_movie_detail_platform_icon);
        TextView tvTitle = view.findViewById(R.id.tv_movie_detail_title);
        TextView tvPlatformName = view.findViewById(R.id.tv_movie_detail_platform_name);
        TextView tvGenreYear = view.findViewById(R.id.tv_movie_detail_genre_year);
        TextView tvRating = view.findViewById(R.id.tv_movie_detail_rating);
        TextView tvMyRating = view.findViewById(R.id.tv_movie_detail_my_rating);
        TextView tvDescription = view.findViewById(R.id.tv_movie_detail_description);
        ProgressBar pbLoading = view.findViewById(R.id.pb_movie_detail_loading);
        MaterialCardView cardExtra = view.findViewById(R.id.card_movie_detail_extra);
        LinearLayout llExtraRows = view.findViewById(R.id.ll_movie_detail_extra_rows);
        MaterialButton btnClose = view.findViewById(R.id.btn_movie_detail_close);
        MaterialButton btnWatch = view.findViewById(R.id.btn_movie_detail_watch);

        view.findViewById(R.id.btn_movie_detail_close_icon).setOnClickListener(v -> dismiss());
        btnClose.setOnClickListener(v -> dismiss());

        // 1. 기본 영화 정보 바인딩
        ivPlatformIcon.setImageResource(baseMovie.getImageResId());
        tvTitle.setText(baseMovie.getTitle());
        tvPlatformName.setText(MovieList.getPlatformName(baseMovie.getPlatformId()));
        tvGenreYear.setText(baseMovie.getGenre() + " · " + baseMovie.getReleaseYear());
        tvRating.setText(String.format(Locale.KOREA, "★ %.1f", baseMovie.getPopularity()));
        tvDescription.setText(baseMovie.getDescription());

        // 2. 내 시청기록에서 진입한 경우 내가 저장한 별점 배지 표시
        if (userRating != null) {
            tvMyRating.setVisibility(View.VISIBLE);
            tvMyRating.setText(String.format(Locale.KOREA, "내 별점 ★ %.1f", userRating));
            ViewCompat.setBackgroundTintList(
                    tvMyRating,
                    ColorStateList.valueOf(Color.parseColor("#FEF3C7"))
            );
            tvMyRating.setTextColor(Color.parseColor("#B45309"));
        } else {
            tvMyRating.setVisibility(View.GONE);
        }

        // 3. 상세 메타데이터 로드
        pbLoading.setVisibility(View.VISIBLE);
        MovieDetailRepository.fetchMovieDetail(baseMovie, userRating, new MovieDetailRepository.DetailCallback() {
            @Override
            public void onSuccess(@NonNull MovieDetailUiModel detail) {
                if (!isAdded()) return;
                pbLoading.setVisibility(View.GONE);

                if (!TextUtils.isEmpty(detail.getDescription())) {
                    tvDescription.setText(detail.getDescription());
                }

                renderExtraSpecs(cardExtra, llExtraRows, detail.getExtraSpecs());

                if (!TextUtils.isEmpty(detail.getDeepLinkUrl())) {
                    btnWatch.setVisibility(View.VISIBLE);
                    btnWatch.setOnClickListener(v -> openExternalUrl(detail.getDeepLinkUrl()));
                } else {
                    btnWatch.setVisibility(View.GONE);
                }
            }

            @Override
            public void onError(@NonNull String message) {
                if (!isAdded()) return;
                pbLoading.setVisibility(View.GONE);
                cardExtra.setVisibility(View.GONE);
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void renderExtraSpecs(MaterialCardView cardContainer,
                                  LinearLayout rowsContainer,
                                  Map<String, String> specs) {
        rowsContainer.removeAllViews();
        if (specs.isEmpty()) {
            cardContainer.setVisibility(View.GONE);
            return;
        }

        cardContainer.setVisibility(View.VISIBLE);
        int index = 0;
        for (Map.Entry<String, String> entry : specs.entrySet()) {
            if (TextUtils.isEmpty(entry.getValue())) continue;

            LinearLayout row = new LinearLayout(requireContext());
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            if (index > 0) {
                rowParams.topMargin = dpToPx(8);
            }
            row.setLayoutParams(rowParams);
            row.setOrientation(LinearLayout.HORIZONTAL);

            TextView tvKey = new TextView(requireContext());
            LinearLayout.LayoutParams keyParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            );
            tvKey.setLayoutParams(keyParams);
            tvKey.setText(entry.getKey());
            tvKey.setTextColor(Color.parseColor("#6B7684"));
            tvKey.setTextSize(13f);

            TextView tvValue = new TextView(requireContext());
            tvValue.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));
            tvValue.setText(entry.getValue());
            tvValue.setTextColor("내 시청 별점".equals(entry.getKey())
                    ? Color.parseColor("#B45309")
                    : Color.parseColor("#191F28"));
            tvValue.setTextSize(13f);
            tvValue.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

            row.addView(tvKey);
            row.addView(tvValue);
            rowsContainer.addView(row);
            index++;
        }

        if (index == 0) {
            cardContainer.setVisibility(View.GONE);
        }
    }

    private void openExternalUrl(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            Toast.makeText(requireContext(), "연결할 수 있는 앱이 없습니다.", Toast.LENGTH_SHORT).show();
        }
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}