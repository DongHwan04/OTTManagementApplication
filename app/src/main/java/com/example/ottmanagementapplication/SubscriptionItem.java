package com.example.ottmanagementapplication;

import androidx.annotation.ColorInt;

public class SubscriptionItem { //구독 정보 관련 클래스입니다 ex) Netflix, YTMusic, Spotify
    private long id;
    private String name;
    private String category;
    private int monthlyPrice;
    private int paymentDay;
    @ColorInt
    private int mainChartColor;
    private int billingMonth;
    private String iconName;

    public SubscriptionItem(long id, String name, String category, int monthlyPrice, int paymentDay, @ColorInt int mainChartColor, int billingMonth, String iconName) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.monthlyPrice = monthlyPrice;
        this.paymentDay = paymentDay;
        this.mainChartColor = mainChartColor;
        this.billingMonth = billingMonth;
        this.iconName = iconName;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getMonthlyPrice() {
        return monthlyPrice;
    }

    public int getPaymentDay() {
        return paymentDay;
    }
    @ColorInt
    public int getMainChartColor() {
        return mainChartColor;
    }

    public int getBillingMonth() { return billingMonth;}

    public void setBillingMonth(int billingMonth) {
        this.billingMonth = billingMonth;
    }
    public String getIconName() {
        return iconName;
    }}