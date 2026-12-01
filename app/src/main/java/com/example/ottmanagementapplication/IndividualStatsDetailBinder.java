package com.example.ottmanagementapplication;

import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.text.TextPaint;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import java.text.NumberFormat;
import java.util.Locale;

public class IndividualStatsDetailBinder {

    private final ImageView ivServiceIcon;
    private final TextView tvServiceName;
    private final TextView tvBillingCycle;
    private final TextView tvBillingDay;
    private final TextView tvFeeValue;
    private final TextView tvEfficientValue;
    private final TextView tvMoreLabel;
    private final TextView tvTrendMetricLabel;
    private final IndividualTrendLineChartView trendLineChart;
    private final LinearLayout llMoreContainer;

    private final TextView tvMoreUsageHours;
    private final TextView tvMoreMomChange;
    private final TextView tvMoreNextBilling;

    private final NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.KOREA);

    @Nullable
    private SubscriptionStatItem currentItem;
    private boolean isMoreExpanded = false;
    private boolean showEfficiencyChart = true; // true: 효율(KRW/h), false: 사용 시간(h)

    public IndividualStatsDetailBinder(@NonNull View detailCardRoot) {
        ivServiceIcon = detailCardRoot.findViewById(R.id.iv_detail_service_icon);
        tvServiceName = detailCardRoot.findViewById(R.id.tv_detail_service_name);
        tvBillingCycle = detailCardRoot.findViewById(R.id.tv_detail_billing_cycle);
        tvBillingDay = detailCardRoot.findViewById(R.id.tv_detail_billing_day);
        tvFeeValue = detailCardRoot.findViewById(R.id.tv_value_detail_monthly_fee);
        tvEfficientValue = detailCardRoot.findViewById(R.id.tv_value_detail_monthly_efficient);
        tvMoreLabel = detailCardRoot.findViewById(R.id.tv_detail_more_label);
        tvTrendMetricLabel = detailCardRoot.findViewById(R.id.tv_detail_trend_metric_label);
        trendLineChart = detailCardRoot.findViewById(R.id.view_detail_trend_line_chart);
        llMoreContainer = detailCardRoot.findViewById(R.id.ll_detail_more_container);

        tvMoreUsageHours = detailCardRoot.findViewById(R.id.tv_detail_more_usage_hours);
        tvMoreMomChange = detailCardRoot.findViewById(R.id.tv_detail_more_mom_change);
        tvMoreNextBilling = detailCardRoot.findViewById(R.id.tv_detail_more_next_billing);

        TextView tvFeeUnit = detailCardRoot.findViewById(R.id.tv_text_detail_monthly_fee);
        TextView tvEfficientUnit = detailCardRoot.findViewById(R.id.tv_text_detail_monthly_efficient);
        applyTextGradient(tvFeeUnit, R.color.krw_gradient_start, R.color.krw_gradient_end);
        applyTextGradient(tvEfficientUnit, R.color.eff_gradient_start, R.color.eff_gradient_end);

        // 더보기 ▼ / 접기 ▲ 토글
        FrameLayout btnMoreToggle = detailCardRoot.findViewById(R.id.btn_detail_more_toggle);
        btnMoreToggle.setOnClickListener(v -> {
            isMoreExpanded = !isMoreExpanded;
            llMoreContainer.setVisibility(isMoreExpanded ? View.VISIBLE : View.GONE);
            tvMoreLabel.setText(isMoreExpanded ? "접기 ▲" : "더보기 ▼");
        });

        // 그래프 지표 전환 (효율 KRW/h <-> 사용 시간 h)
        FrameLayout btnMetricToggle = detailCardRoot.findViewById(R.id.btn_detail_trend_metric_toggle);
        btnMetricToggle.setOnClickListener(v -> {
            showEfficiencyChart = !showEfficiencyChart;
            tvTrendMetricLabel.setText(showEfficiencyChart ? "효율 (KRW/h)" : "사용 시간 (h)");
            updateTrendChart();
        });
    }

    public void bind(@NonNull SubscriptionStatItem item) {
        this.currentItem = item;

        ivServiceIcon.setImageResource(item.getIconResId());
        tvServiceName.setText(item.getName());
        tvBillingCycle.setText(item.getBillingCycle());
        tvBillingDay.setText("매월 " + item.getBillingDay() + "일 결제");

        tvFeeValue.setText(numberFormat.format(item.getMonthlyFeeKrw()));
        tvEfficientValue.setText(numberFormat.format(item.getEfficiencyKrwPerHour()));

        // 더보기 상세 항목 바인딩
        float[] hours = item.getMonthlyUsageHours();
        int latestHours = (hours != null && hours.length >= 4) ? Math.round(hours[3]) : 0;
        int prevHours = (hours != null && hours.length >= 3) ? Math.round(hours[2]) : 0;

        tvMoreUsageHours.setText(latestHours + "시간");

        if (prevHours > 0) {
            int diffPercent = Math.round(((latestHours - prevHours) * 100f) / prevHours);
            if (diffPercent >= 0) {
                tvMoreMomChange.setText("+" + diffPercent + "% 증가 (" + prevHours + "h → " + latestHours + "h)");
                tvMoreMomChange.setTextColor(Color.parseColor("#48B84E"));
            } else {
                tvMoreMomChange.setText(diffPercent + "% 감소 (" + prevHours + "h → " + latestHours + "h)");
                tvMoreMomChange.setTextColor(Color.parseColor("#FF5A5F"));
            }
        } else {
            tvMoreMomChange.setText("-");
            tvMoreMomChange.setTextColor(Color.parseColor("#4E5968"));
        }

        tvMoreNextBilling.setText(String.format(Locale.KOREA, "2026.12.%02d", item.getBillingDay()));

        updateTrendChart();
    }

    private void updateTrendChart() {
        if (currentItem == null) return;
        float[] data = showEfficiencyChart
                ? currentItem.getMonthlyEfficiencies()
                : currentItem.getMonthlyUsageHours();
        String unit = showEfficiencyChart ? " KRW/h" : "h";
        trendLineChart.setTrendData(data, currentItem.getMainChartColor(), unit);
    }

    private void applyTextGradient(TextView textView, @ColorRes int startColorRes, @ColorRes int endColorRes) {
        textView.post(() -> {
            TextPaint paint = textView.getPaint();
            float width = paint.measureText(textView.getText().toString());
            if (width <= 0) width = 80f;
            int startColor = ContextCompat.getColor(textView.getContext(), startColorRes);
            int endColor = ContextCompat.getColor(textView.getContext(), endColorRes);
            paint.setShader(new LinearGradient(
                    0f, 0f, width, 0f,
                    new int[]{startColor, endColor},
                    null,
                    Shader.TileMode.CLAMP
            ));
            textView.invalidate();
        });
    }
}