package com.example.ottmanagementapplication;

import androidx.annotation.ColorInt;
import androidx.annotation.DrawableRes;

public class SubscriptionStatItem { //MainStates에서 화면표시용 클래스
    private final long id;
    private final String name;
    private final String category; // "영상" 또는 "음악"
    @DrawableRes
    private final int iconResId;
    private final int monthlyFeeKrw;
    private final int efficiencyKrwPerHour;
    @ColorInt
    private final int chartColor;
    private final float[] monthlyUsageHours;   // 7월, 8월, 9월, 10월 사용 시간 (h)
    private final float[] monthlyEfficiencies; // 7월, 8월, 9월, 10월 시간당 효율 (KRW/h)
    private final String billingCycle;         // "월간" 또는 "연간"
    private final int billingDay;              // 결제일 (예: 15)

    //SubscriptionItem에서 정보를 받아와서 차트 색깔등 없는 정보만 추가로 지정
    public SubscriptionStatItem(SubscriptionItem item,
                                @DrawableRes int iconResId,
                                int efficiencyKrwPerHour,
                                @ColorInt int chartColor,
                                float[] monthlyUsageHours,
                                float[] monthlyEfficiencies,
                                String billingCycle) {
        this.id = item.getId();
        this.name = item.getName();
        this.category = item.getCategory();
        this.iconResId = iconResId;
        this.monthlyFeeKrw = item.getMonthlyPrice();
        this.efficiencyKrwPerHour = efficiencyKrwPerHour;
        this.chartColor = chartColor;
        this.monthlyUsageHours = monthlyUsageHours;
        this.monthlyEfficiencies = monthlyEfficiencies;
        this.billingCycle = billingCycle;
        this.billingDay = item.getPaymentDay();
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getIconResId() { return iconResId; }
    public int getMonthlyFeeKrw() { return monthlyFeeKrw; }
    public int getEfficiencyKrwPerHour() { return efficiencyKrwPerHour; }
    public int getChartColor() { return chartColor; }
    public float[] getMonthlyUsageHours() { return monthlyUsageHours; }
    public float[] getMonthlyEfficiencies() { return monthlyEfficiencies; }
    public String getBillingCycle() { return billingCycle; }
    public int getBillingDay() { return billingDay; }
}