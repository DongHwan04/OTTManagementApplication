package com.example.ottmanagementapplication;

import static com.google.android.material.internal.ViewUtils.dpToPx;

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
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class MainVideoFragment extends Fragment {
    private final NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.KOREA);

    public MainVideoFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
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

        // 2. 공용 더미 저장소에서 "영상" 카테고리 데이터 조회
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

        //유저 아이디와 객체 입력
        //int userId = UserCurrent.getInstance(requireContext()).getUserId();
        //User user = UserCurrent.getInstance(requireContext()).getCurrentUser();
        //현재 시청 기록을 따로 가져올 수 없기 때문에 이 부분에만 더미데이터 사용
        int userId = 1;
        User user = UserMap.getUserById(1);

        //1. recent adapter연결
        RecyclerView rvRecentVideos = view.findViewById(R.id.rv_recent_videos);
        LinearLayoutManager recentLayoutManager = new LinearLayoutManager(
                requireContext(), LinearLayoutManager.HORIZONTAL, false
        );
        rvRecentVideos.setLayoutManager(recentLayoutManager);
        List<Movie> recentMovies = user.getRecentMovies();
        VideoRecentAdapter videoRecentAdapter = new VideoRecentAdapter(recentMovies);
        rvRecentVideos.setAdapter(videoRecentAdapter);

        //2. recommend adapter연결
        RecyclerView rvRecommendVideos = view.findViewById(R.id.rv_recommended_videos);
        LinearLayoutManager recommendLayoutManager = new LinearLayoutManager(
                requireContext(), LinearLayoutManager.HORIZONTAL, false
        );
        rvRecommendVideos.setLayoutManager(recommendLayoutManager);
        List<Movie> recommendMovies = new MovieRecommender(userId).recommend();
        VideoRecommendAdapter videoRecommendAdapter = new VideoRecommendAdapter(recommendMovies);
        rvRecommendVideos.setAdapter(videoRecommendAdapter);

        //3. communityTop adapter연결
        RecyclerView rvCommunityTop = view.findViewById(R.id.rv_community_top);
        LinearLayoutManager communityTopLayoutManager = new LinearLayoutManager(
                requireContext(), LinearLayoutManager.HORIZONTAL, false
        );
        rvCommunityTop.setLayoutManager(communityTopLayoutManager);
        List<Movie> topMovies = MovieList.getTopMovies();
        VideoCommunityTopAdapter communityTopAdapter = new VideoCommunityTopAdapter(topMovies);
        rvCommunityTop.setAdapter(communityTopAdapter);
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