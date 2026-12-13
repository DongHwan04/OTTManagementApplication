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
        List<SubscriptionStatItem> sortedList = new ArrayList<>(currentItems);

        if (sortByPriceDesc) {
            // 가격 높은 순 정렬
            Collections.sort(sortedList, (a, b) -> b.getMonthlyFeeKrw() - a.getMonthlyFeeKrw());
        } else {
            // 시간당 비용(원/시간) 낮은 순 정렬, 사용 기록 없는 건 뒤로 보냄
            Collections.sort(sortedList, (a, b) -> {
                if (a.hasUsage() && !b.hasUsage()) {
                    return -1;
                }
                if (!a.hasUsage() && b.hasUsage()) {
                    return 1;
                }
                return Integer.compare(a.getEfficiencyKrwPerHour(), b.getEfficiencyKrwPerHour());
            });
        }

        int totalFee = 0;
        int efficiencyTotal = 0;
        int activeCount = 0;

        for (SubscriptionStatItem item : sortedList) {
            totalFee += item.getMonthlyFeeKrw();
            if (item.hasUsage()) {
                efficiencyTotal += item.getEfficiencyKrwPerHour();
                activeCount++;
            }
        }

        tvTotalAmountValue.setText(numberFormat.format(totalFee));

        if (activeCount > 0) {
            int avgEfficiency = Math.round((float) efficiencyTotal / activeCount);
            tvTotalEfficientValue.setText(numberFormat.format(avgEfficiency));
        } else {
            tvTotalEfficientValue.setText("-");
        }

        chartPagerAdapter.submitData(sortedList, currentDeltas);
        serviceListAdapter.submitList(sortedList, !sortByPriceDesc);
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