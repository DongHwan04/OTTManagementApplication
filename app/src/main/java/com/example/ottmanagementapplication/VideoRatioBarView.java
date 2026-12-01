package com.example.ottmanagementapplication;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class VideoRatioBarView extends View {

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint segmentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path capsuleClipPath = new Path();
    private final RectF barRect = new RectF();

    private final List<SubscriptionStatItem> videoItems = new ArrayList<>();

    public VideoRatioBarView(Context context) {
        super(context);
        init();
    }

    public VideoRatioBarView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public VideoRatioBarView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        trackPaint.setStyle(Paint.Style.FILL);
        trackPaint.setColor(Color.parseColor("#E5E8EB"));
        segmentPaint.setStyle(Paint.Style.FILL);
    }

    public void setVideoSubscriptions(List<SubscriptionStatItem> items) {
        videoItems.clear();
        if (items != null) {
            videoItems.addAll(items);
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float width = getWidth();
        float height = getHeight();
        if (width <= 0 || height <= 0) return;

        float radius = height / 2f;
        barRect.set(0f, 0f, width, height);

        // 1. 기본 회색 캡슐 트랙
        canvas.drawRoundRect(barRect, radius, radius, trackPaint);

        int totalFee = 0;
        for (SubscriptionStatItem item : videoItems) {
            totalFee += Math.max(0, item.getMonthlyFeeKrw());
        }
        if (totalFee <= 0) return;

        // 2. 양 끝 둥근 캡슐 영역으로 클리핑 후 비율별 색상 블록 렌더링
        capsuleClipPath.reset();
        capsuleClipPath.addRoundRect(barRect, radius, radius, Path.Direction.CW);

        canvas.save();
        canvas.clipPath(capsuleClipPath);

        float currentLeft = 0f;
        for (int i = 0; i < videoItems.size(); i++) {
            SubscriptionStatItem item = videoItems.get(i);
            int fee = Math.max(0, item.getMonthlyFeeKrw());
            if (fee == 0) continue;

            float segWidth = (i == videoItems.size() - 1)
                    ? (width - currentLeft)
                    : (width * (fee / (float) totalFee));

            int startColor = item.getMainChartColor();
            int endColor = darkenColor(startColor, 0.72f);

            segmentPaint.setShader(new LinearGradient(
                    currentLeft, 0f, currentLeft + segWidth, 0f,
                    startColor, endColor,
                    Shader.TileMode.CLAMP
            ));

            canvas.drawRect(currentLeft, 0f, currentLeft + segWidth, height, segmentPaint);
            currentLeft += segWidth;
        }

        canvas.restore();
    }

    private int darkenColor(int color, float factor) {
        int r = Math.max(0, Math.round(Color.red(color) * factor));
        int g = Math.max(0, Math.round(Color.green(color) * factor));
        int b = Math.max(0, Math.round(Color.blue(color) * factor));
        return Color.argb(Color.alpha(color), r, g, b);
    }
}