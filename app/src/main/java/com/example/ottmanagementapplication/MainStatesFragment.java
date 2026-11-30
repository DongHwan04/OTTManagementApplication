package com.example.ottmanagementapplication;

import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.os.Bundle;
import android.text.TextPaint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainStatesFragment extends Fragment {

    private int selectedPosition = -1;
    private final List<SubscriptionStatItem> allStatItems = new ArrayList<>();
    private final List<Integer> iconResList = new ArrayList<>();

    private View cardIndividualStats;
    private SubscriptionIconAdapter iconAdapter;
    private IndividualStatsDetailBinder individualBinder;
    private TotalStatsSummaryBinder summaryBinder;

    public MainStatesFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_main_states, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView rvIcons = view.findViewById(R.id.rv_subscription_icons);
        cardIndividualStats = view.findViewById(R.id.include_individual_stats);
        View cardTotalStats = view.findViewById(R.id.include_total_stats);

        // 전체 요약 카드 단위 텍스트 그라데이션 적용
        TextView tvTotalEfficientUnit = cardTotalStats.findViewById(R.id.tv_stats_total_efficient_KRW_h);
        TextView tvTotalFeeUnit = cardTotalStats.findViewById(R.id.tv_stats_total_amount_KRW);
        applyTextGradient(tvTotalEfficientUnit, R.color.eff_gradient_start, R.color.eff_gradient_end);
        applyTextGradient(tvTotalFeeUnit, R.color.krw_gradient_start, R.color.krw_gradient_end);

        // 1. 공용 저장소에서 전체 구독 통계 데이터 조회
        refreshStatLists();

        // 2. 개별 상세 카드 및 전체 요약 차트 바인더 연결
        individualBinder = new IndividualStatsDetailBinder(cardIndividualStats);
        summaryBinder = new TotalStatsSummaryBinder(cardTotalStats);
        summaryBinder.bind(allStatItems, StatRepository.getAllEfficiencyDeltas());

        // 3. 상단 가로 아이콘 목록 추출 및 선택/해제 이벤트 연결
        iconAdapter = new SubscriptionIconAdapter(iconResList, position -> {
            if (selectedPosition == position && cardIndividualStats.getVisibility() == View.VISIBLE) {
                cardIndividualStats.setVisibility(View.GONE);
                selectedPosition = -1;
            } else {
                individualBinder.bind(allStatItems.get(position));
                cardIndividualStats.setVisibility(View.VISIBLE);
                selectedPosition = position;
            }
            if (rvIcons.getAdapter() instanceof SubscriptionIconAdapter) {
                ((SubscriptionIconAdapter) rvIcons.getAdapter()).setSelectedPosition(selectedPosition);
            }
        });
        rvIcons.setAdapter(iconAdapter);
    }

    @Override
    public void onResume() { //화면 갱신 메소드 override
        super.onResume();
        if (summaryBinder == null || iconAdapter == null) return;

        // 화면 복귀 시 최신 구독 통계 반영 및 선택/상세 카드 상태 초기화
        StatRepository.refresh(requireContext());
        selectedPosition = -1;
        if (cardIndividualStats != null) {
            cardIndividualStats.setVisibility(View.GONE);
        }

        refreshStatLists();
        summaryBinder.bind(allStatItems, StatRepository.getAllEfficiencyDeltas());
        iconAdapter.setSelectedPosition(-1);
    }

    private void refreshStatLists() { //구독목록 리스트 갱신
        allStatItems.clear();
        allStatItems.addAll(StatRepository.getAllStats(requireContext()));

        iconResList.clear();
        for (SubscriptionStatItem item : allStatItems) {
            iconResList.add(item.getIconResId());
        }
    }

    private void applyTextGradient(TextView textView, @ColorRes int startColorRes, @ColorRes int endColorRes) {
        TextPaint paint = textView.getPaint();
        float width = paint.measureText(textView.getText().toString());
        int startColor = ContextCompat.getColor(textView.getContext(), startColorRes);
        int endColor = ContextCompat.getColor(textView.getContext(), endColorRes);

        Shader textShader = new LinearGradient(
                0f, 0f, width, 0f,
                new int[]{startColor, endColor},
                null,
                Shader.TileMode.CLAMP
        );
        paint.setShader(textShader);
        textView.invalidate();
    }
}