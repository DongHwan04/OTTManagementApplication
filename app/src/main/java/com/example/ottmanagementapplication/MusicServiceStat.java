package com.example.ottmanagementapplication;

import androidx.annotation.DrawableRes;

public class MusicServiceStat {
    private final String id;
    private final String serviceName;
    @DrawableRes
    private final int iconResId;
    private final String billingCycle;      // "월" 또는 "연"
    private final int billingDay;           // 결제일 (예: 15)
    private final int priceKrw;             // 월 환산 금액
    private final int usageHoursThisMonth;  // 이번 달 이용 시간
    private final int efficiencyKrwPerHour; // 시간당 효율 (KRW / h)

    public MusicServiceStat(String id, String serviceName, @DrawableRes int iconResId,
                            String billingCycle, int billingDay, int priceKrw,
                            int usageHoursThisMonth) {
        this.id = id;
        this.serviceName = serviceName;
        this.iconResId = iconResId;
        this.billingCycle = billingCycle;
        this.billingDay = billingDay;
        this.priceKrw = priceKrw;
        this.usageHoursThisMonth = usageHoursThisMonth;
        this.efficiencyKrwPerHour = usageHoursThisMonth > 0
                ? Math.round((float) priceKrw / usageHoursThisMonth)
                : priceKrw;
    }

    public String getId() { return id; }
    public String getServiceName() { return serviceName; }
    public int getIconResId() { return iconResId; }
    public String getBillingCycle() { return billingCycle; }
    public int getBillingDay() { return billingDay; }
    public int getPriceKrw() { return priceKrw; }
    public int getUsageHoursThisMonth() { return usageHoursThisMonth; }
    public int getEfficiencyKrwPerHour() { return efficiencyKrwPerHour; }
}