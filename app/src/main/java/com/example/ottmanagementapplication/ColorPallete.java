package com.example.ottmanagementapplication;

import android.graphics.Color;

//차트 색깔 지정용 팔레트
public class ColorPallete {

    private final int[] colors = {
            Color.parseColor("#FF2F6E"),
            Color.parseColor("#3B82F6"),
            Color.parseColor("#10B981"),
            Color.parseColor("#F59E0B"),
            Color.parseColor("#8B5CF6"),
            Color.parseColor("#06B6D4")
    };

    private int index = 0;

    public int nextColor() {
        int color = colors[index];
        index = index + 1;

        if (index >= colors.length) {
            index = 0;
        }

        return color;
    }

    public int colorAt(int index) {
        if (index < 0) {
            index = 0;
        }
        return colors[index % colors.length];
    }

    public void reset() {
        index = 0;
    }
}