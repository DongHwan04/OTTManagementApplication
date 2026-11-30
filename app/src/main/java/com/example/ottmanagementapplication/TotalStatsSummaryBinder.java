package com.example.ottmanagementapplication;

import android.graphics.Color;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class TotalStatsSummaryBinder {

    private static final String[] PAGE_TITLES = {"10월", "사용 시간", "평균 효율", "개별 효율"};

    private final TextView tvChartTitle;
    private final TextView tvSortLabel;
    private final TextView tvTotalAmountValue;
    private final TextView tvTotalEfficientValue;
    private final ViewPager2 viewPager;
    private final View[] indicators;

    private final StatsChartPagerAdapter chartPagerAdapter;
    private final StatsSummaryServiceAdapter serviceListAdapter;
    private final NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.KOREA);

    private final List<SubscriptionStatItem> currentItems = new ArrayList<>();
    private float[] currentDeltas = {24f, -36f, -20f, 42f};
    private boolean sortByPriceDesc = true;

    public TotalStatsSummaryBinder(@NonNull View totalStatsCardRoot) {
        tvChartTitle = totalStatsCardRoot.findViewById(R.id.tv_stats_chart_title);
        tvSortLabel = totalStatsCardRoot.findViewById(R.id.tv_stats_sort_label);
        tvTotalAmountValue = totalStatsCardRoot.findViewById(R.id.tv_stats_total_amount_value);
        tvTotalEfficientValue = totalStatsCardRoot.findViewById(R.id.tv_stats_total_efficient_value);
        viewPager = totalStatsCardRoot.findViewById(R.id.vp_stats_charts);

        indicators = new View[]{
                totalStatsCardRoot.findViewById(R.id.indicator_chart_0),
                totalStatsCardRoot.findViewById(R.id.indicator_chart_1),
                totalStatsCardRoot.findViewById(R.id.indicator_chart_2),
                totalStatsCardRoot.findViewById(R.id.indicator_chart_3)
        };

        chartPagerAdapter = new StatsChartPagerAdapter();
        viewPager.setAdapter(chartPagerAdapter);
        viewPager.setOffscreenPageLimit(3);

        RecyclerView rvServices = totalStatsCardRoot.findViewById(R.id.rv_stats_total_services);
        serviceListAdapter = new StatsSummaryServiceAdapter();
        rvServices.setAdapter(serviceListAdapter);

        // 페이지 스와이프 시 상단 제목 & 4칸 인디케이터 동기화
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updatePageHeaderAndIndicator(position);
            }
        });

        // 인디케이터 클릭 시 해당 페이지로 즉시 이동
        for (int i = 0; i < indicators.length; i++) {
            final int targetPage = i;
            indicators[i].setOnClickListener(v -> viewPager.setCurrentItem(targetPage, true));
        }

        // 정렬 토글 (▼ 가격순 <-> ▼ 효율순)
        FrameLayout btnSort = totalStatsCardRoot.findViewById(R.id.btn_stats_sort);
        btnSort.setOnClickListener(v -> {
            sortByPriceDesc = !sortByPriceDesc;
            tvSortLabel.setText(sortByPriceDesc ? "▼ 가격순" : "▼ 효율순");
            refreshSortedData();
        });

        updatePageHeaderAndIndicator(0);
    }

    public void bind(List<SubscriptionStatItem> items, float[] efficiencyDeltas) {
        currentItems.clear();
        if (items != null) currentItems.addAll(items);
        if (efficiencyDeltas != null && efficiencyDeltas.length == 4) {
            this.currentDeltas = efficiencyDeltas;
        }
        refreshSortedData();
    }

    private void refreshSortedData() {
        List<SubscriptionStatItem> sorted = new ArrayList<>(currentItems);
        if (sortByPriceDesc) {
            Collections.sort(sorted, (a, b) -> Integer.compare(b.getMonthlyFeeKrw(), a.getMonthlyFeeKrw()));
        } else {
            Collections.sort(sorted, (a, b) -> Integer.compare(a.getEfficiencyKrwPerHour(), b.getEfficiencyKrwPerHour()));
        }

        int totalAmount = 0;
        int effSum = 0;
        for (SubscriptionStatItem item : sorted) {
            totalAmount += item.getMonthlyFeeKrw();
            effSum += item.getEfficiencyKrwPerHour();
        }
        int avgEfficiency = sorted.isEmpty() ? 0 : Math.round((float) effSum / sorted.size());

        tvTotalAmountValue.setText(numberFormat.format(totalAmount));
        tvTotalEfficientValue.setText(numberFormat.format(avgEfficiency));

        chartPagerAdapter.submitData(sorted, currentDeltas);
        // sortByPriceDesc == false(효율순)일 때 하단 막대 및 수치를 효율 모드로 전환
        serviceListAdapter.submitList(sorted, !sortByPriceDesc);
    }

    private void updatePageHeaderAndIndicator(int position) {
        if (position >= 0 && position < PAGE_TITLES.length) {
            tvChartTitle.setText(PAGE_TITLES[position]);
        }
        for (int i = 0; i < indicators.length; i++) {
            indicators[i].setBackgroundColor(i == position
                    ? Color.parseColor("#4DD0B1")
                    : Color.parseColor("#D1D6DB"));
        }
    }
}