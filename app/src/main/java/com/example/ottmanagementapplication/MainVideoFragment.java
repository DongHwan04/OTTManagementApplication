package com.example.ottmanagementapplication;

import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.os.Bundle;
import android.text.TextPaint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainVideoFragment extends Fragment {

    private final NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.KOREA);

    private RecyclerView rvRecentVideos;
    private RecyclerView rvRecommendVideos;
    private RecyclerView rvCommunityTop;

    private TextView tvRecentEmpty;
    private TextView tvRecommendEmpty;
    private View cardCommunityTopContainer;
    private TextView tvCommunityTopEmpty;

    private List<Movie> allRecentMovies = new ArrayList<>();
    private List<Movie> allRecommendMovies = new ArrayList<>();
    private List<Movie> allTopMovies = new ArrayList<>();
    private VideoFilterHelper videoFilterHelper;

    public MainVideoFragment() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_main_video, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. 비디오 총 금액 / 총 효율 뷰 바인딩 및 단위 그라데이션 적용
        TextView tvTotalFeeUnit = view.findViewById(R.id.tv_stats_total_video_amount_KRW);
        TextView tvTotalEfficientUnit = view.findViewById(R.id.tv_stats_total_video_efficient_KRW_h);
        TextView tvTotalFeeValue = view.findViewById(R.id.tv_total_video_monthly_amount);
        TextView tvTotalEfficientValue = view.findViewById(R.id.tv_total_video_monthly_efficient);

        applyTextGradient(tvTotalFeeUnit, R.color.krw_gradient_start, R.color.krw_gradient_end);
        applyTextGradient(tvTotalEfficientUnit, R.color.eff_gradient_start, R.color.eff_gradient_end);

        // 2. StatRepository에서 "영상" 카테고리 데이터 조회
        List<SubscriptionStatItem> videoItems =
                StatRepository.getStatsByCategory(requireContext(), StatRepository.CATEGORY_VIDEO);

        int totalAmount = 0;
        int effSum = 0;
        for (SubscriptionStatItem item : videoItems) {
            totalAmount += item.getMonthlyFeeKrw();
            effSum += item.getEfficiencyKrwPerHour();
        }
        int avgEfficiency = videoItems.isEmpty() ? 0 : Math.round((float) effSum / videoItems.size());

        tvTotalFeeValue.setText(numberFormat.format(totalAmount));
        tvTotalEfficientValue.setText(numberFormat.format(avgEfficiency));

        // 3. 겹쳐진 원형 비디오 서비스 아이콘 나열
        LinearLayout llActiveIcons = view.findViewById(R.id.ll_active_video_icons);
        renderOverlappingVideoIcons(llActiveIcons, videoItems);

        // 4. 캡슐형 가로 비율 막대 바인딩
        VideoRatioBarView ratioBarView = view.findViewById(R.id.view_video_ratio_bar);
        if (ratioBarView != null) {
            ratioBarView.setVideoSubscriptions(videoItems);
        }

        // 5. 콘텐츠 섹션 RecyclerView 및 빈 상태 뷰 초기화
        rvRecentVideos = view.findViewById(R.id.rv_recent_videos);
        rvRecommendVideos = view.findViewById(R.id.rv_recommended_videos);
        rvCommunityTop = view.findViewById(R.id.rv_community_top);

        tvRecentEmpty = view.findViewById(R.id.tv_recent_videos_empty);
        tvRecommendEmpty = view.findViewById(R.id.tv_recommended_videos_empty);
        cardCommunityTopContainer = view.findViewById(R.id.card_community_top_container);
        tvCommunityTopEmpty = view.findViewById(R.id.tv_community_top_empty);

        rvRecentVideos.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        rvRecommendVideos.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        rvCommunityTop.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));

        // 6. 유저 시청 기록 / 추천 / 커뮤니티 TOP 원본 데이터 로드
        int userId = 1;
        User user = UserMap.getUserById(userId);
        if (user != null && user.getRecentMovies() != null) {
            allRecentMovies = user.getRecentMovies();
        }
        allRecommendMovies = new MovieRecommender(userId).recommend();
        allTopMovies = MovieList.getTopMovies();

        // 7. 플랫폼 + 장르 2단 필터 헬퍼 연결 및 초기 목록 바인딩
        LinearLayout llPlatformFilters = view.findViewById(R.id.ll_video_platform_filters);
        LinearLayout llGenreFilters = view.findViewById(R.id.ll_video_genre_filters);
        TextView tvFilterReset = view.findViewById(R.id.tv_video_filter_reset);

        videoFilterHelper = new VideoFilterHelper(
                requireContext(),
                llPlatformFilters,
                llGenreFilters,
                tvFilterReset,
                (selectedPlatformId, selectedGenre) -> applyMovieFilters()
        );

        applyMovieFilters();
    }

    private void applyMovieFilters() {
        List<Movie> filteredRecent = videoFilterHelper.filterMovies(allRecentMovies);
        List<Movie> filteredRecommend = videoFilterHelper.filterMovies(allRecommendMovies);
        List<Movie> filteredTop = videoFilterHelper.filterMovies(allTopMovies);

        // 1) 최근 본 영상 갱신
        rvRecentVideos.setAdapter(new VideoRecentAdapter(filteredRecent));
        rvRecentVideos.setVisibility(filteredRecent.isEmpty() ? View.GONE : View.VISIBLE);
        if (tvRecentEmpty != null) {
            tvRecentEmpty.setVisibility(filteredRecent.isEmpty() ? View.VISIBLE : View.GONE);
        }

        // 2) 추천 콘텐츠 갱신
        rvRecommendVideos.setAdapter(new VideoRecommendAdapter(filteredRecommend));
        rvRecommendVideos.setVisibility(filteredRecommend.isEmpty() ? View.GONE : View.VISIBLE);
        if (tvRecommendEmpty != null) {
            tvRecommendEmpty.setVisibility(filteredRecommend.isEmpty() ? View.VISIBLE : View.GONE);
        }

        // 3) 커뮤니티 언급 TOP 갱신
        rvCommunityTop.setAdapter(new VideoCommunityTopAdapter(filteredTop));
        if (cardCommunityTopContainer != null) {
            cardCommunityTopContainer.setVisibility(filteredTop.isEmpty() ? View.GONE : View.VISIBLE);
        }
        if (tvCommunityTopEmpty != null) {
            tvCommunityTopEmpty.setVisibility(filteredTop.isEmpty() ? View.VISIBLE : View.GONE);
        }
        OnMovieClickListener movieClickListener = movie ->
                MovieDetailBottomSheet.show(getChildFragmentManager(), movie);

        VideoRecentAdapter recentAdapter = new VideoRecentAdapter(filteredRecent);
        recentAdapter.setOnMovieClickListener(movieClickListener);
        rvRecentVideos.setAdapter(recentAdapter);

        VideoRecommendAdapter recommendAdapter = new VideoRecommendAdapter(filteredRecommend);
        recommendAdapter.setOnMovieClickListener(movieClickListener);
        rvRecommendVideos.setAdapter(recommendAdapter);

        VideoCommunityTopAdapter topAdapter = new VideoCommunityTopAdapter(filteredTop);
        topAdapter.setOnMovieClickListener(movieClickListener);
        rvCommunityTop.setAdapter(topAdapter);
    }

    private void renderOverlappingVideoIcons(LinearLayout container, List<SubscriptionStatItem> items) {
        container.removeAllViews();
        int sizePx = dpToPx(34);
        int overlapMarginPx = dpToPx(-10);
        int radiusPx = sizePx / 2;
        int strokePx = dpToPx(2);

        for (int i = 0; i < items.size(); i++) {
            SubscriptionStatItem item = items.get(i);
            MaterialCardView card = new MaterialCardView(requireContext());
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(sizePx, sizePx);
            if (i < items.size() - 1) {
                params.setMarginEnd(overlapMarginPx);
            }
            card.setLayoutParams(params);
            card.setRadius(radiusPx);
            card.setCardElevation(0f);
            card.setCardBackgroundColor(Color.WHITE);
            card.setStrokeWidth(strokePx);
            card.setStrokeColor(Color.parseColor("#F9FAFB"));

            ImageView iv = new ImageView(requireContext());
            iv.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            iv.setImageResource(item.getIconResId());
            iv.setContentDescription(item.getName());

            card.addView(iv);
            container.addView(card);
        }
    }

    private void applyTextGradient(TextView textView, @ColorRes int startColorRes, @ColorRes int endColorRes) {
        TextPaint paint = textView.getPaint();
        float width = paint.measureText(textView.getText().toString());
        int startColor = ContextCompat.getColor(textView.getContext(), startColorRes);
        int endColor = ContextCompat.getColor(textView.getContext(), endColorRes);

        Shader shader = new LinearGradient(
                0f, 0f, width, 0f,
                new int[]{startColor, endColor},
                null,
                Shader.TileMode.CLAMP
        );
        paint.setShader(shader);
        textView.invalidate();
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}