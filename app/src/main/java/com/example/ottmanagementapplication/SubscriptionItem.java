package com.example.ottmanagementapplication;

public class SubscriptionItem { //구독 정보 관련 클래스입니다 ex) Netflix, YTMusic, Spotify
    private long id;
    private String name;
    private String category;
    private int monthlyPrice;
    private int paymentDay;

    public SubscriptionItem(long id, String name, String category, int monthlyPrice, int paymentDay) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.monthlyPrice = monthlyPrice;
        this.paymentDay = paymentDay;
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
}