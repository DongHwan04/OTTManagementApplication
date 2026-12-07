package com.example.ottmanagementapplication;

import androidx.annotation.ColorInt;
import androidx.annotation.DrawableRes;

public class ServiceIconOption {
    private final String defaultName;
    private final String defaultCategory; // "영상" 또는 "음악"
    @DrawableRes
    private final int iconResId;
    @ColorInt
    private final int chartColor;

    public ServiceIconOption(String defaultName, String defaultCategory,
                             @DrawableRes int iconResId, @ColorInt int chartColor) {
        this.defaultName = defaultName;
        this.defaultCategory = defaultCategory;
        this.iconResId = iconResId;
        this.chartColor = chartColor;
    }

    public String getDefaultName() { return defaultName; }
    public String getDefaultCategory() { return defaultCategory; }
    public int getIconResId() { return iconResId; }
    public int getChartColor() { return chartColor; }
}