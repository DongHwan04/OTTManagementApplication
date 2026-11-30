package com.example.ottmanagementapplication;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class StackedMonthBarChartView extends View {

    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint monthTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clipPath = new Path();
    private final RectF barClipRect = new RectF();

    private final String[] months = {"7월", "8월", "9월", "10월"};
    private final List<Integer> seriesColors = new ArrayList<>();
    // monthStacks[monthIdx][serviceIdx]
    private float[][] monthStacks = new float[4][0];
    private float maxScale = 100f;

    public StackedMonthBarChartView(Context context) {
        super(context);
        init();
    }

    public StackedMonthBarChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public StackedMonthBarChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        float density = getResources().getDisplayMetrics().density;

        gridPaint.setColor(Color.parseColor("#D1D6DB"));
        gridPaint.setStrokeWidth(1f * density);

        axisTextPaint.setColor(Color.parseColor("#8B95A1"));
        axisTextPaint.setTextSize(11f * density);
        axisTextPaint.setTextAlign(Paint.Align.LEFT);

        monthTextPaint.setColor(Color.parseColor("#333D4B"));
        monthTextPaint.setTextSize(12f * density);
        monthTextPaint.setTextAlign(Paint.Align.CENTER);
        monthTextPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        barPaint.setStyle(Paint.Style.FILL);
    }

    public void setChartData(List<Integer> colors, float[][] stacksByMonth, float maxY) {
        seriesColors.clear();
        if (colors != null) seriesColors.addAll(colors);
        this.monthStacks = stacksByMonth != null ? stacksByMonth : new float[4][0];
        this.maxScale = maxY > 0 ? maxY : 100f;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float density = getResources().getDisplayMetrics().density;
        float topPad = 14f * density;
        float bottomPad = 26f * density;
        float leftPad = 8f * density;
        float rightAxisWidth = 34f * density;

        float chartRight = getWidth() - rightAxisWidth;
        float chartBottom = getHeight() - bottomPad;
        float chartHeight = chartBottom - topPad;
        if (chartHeight <= 0) return;

        // 가로 보조선 (100, 50, 0)
        float midY = topPad + (chartHeight / 2f);
        canvas.drawLine(leftPad, topPad, chartRight, topPad, gridPaint);
        canvas.drawLine(leftPad, midY, chartRight, midY, gridPaint);
        canvas.drawLine(leftPad, chartBottom, chartRight, chartBottom, gridPaint);

        canvas.drawText(String.valueOf((int) maxScale), chartRight + 6f * density, topPad + 4f * density, axisTextPaint);
        canvas.drawText(String.valueOf((int) (maxScale / 2f)), chartRight + 6f * density, midY + 4f * density, axisTextPaint);

        int colCount = months.length;
        float colWidth = (chartRight - leftPad) / colCount;
        float barWidth = Math.min(22f * density, colWidth * 0.42f);
        float cornerRadius = barWidth / 2f;

        for (int m = 0; m < colCount; m++) {
            float cx = leftPad + colWidth * (m + 0.5f);
            canvas.drawText(months[m], cx, getHeight() - 6f * density, monthTextPaint);

            if (m >= monthStacks.length || monthStacks[m] == null) continue;
            float[] segments = monthStacks[m];

            float totalVal = 0f;
            for (float v : segments) totalVal += v;
            if (totalVal <= 0f) continue;

            float totalHeight = Math.min(chartHeight, (totalVal / maxScale) * chartHeight);
            float barTop = chartBottom - totalHeight;

            // 막대 외곽 상단 라운드 클리핑
            clipPath.reset();
            barClipRect.set(cx - barWidth / 2f, barTop, cx + barWidth / 2f, chartBottom);
            float[] radii = {cornerRadius, cornerRadius, cornerRadius, cornerRadius, 0f, 0f, 0f, 0f};
            clipPath.addRoundRect(barClipRect, radii, Path.Direction.CW);

            canvas.save();
            canvas.clipPath(clipPath);

            float currentBottom = chartBottom;
            for (int s = 0; s < segments.length; s++) {
                float segH = (segments[s] / totalVal) * totalHeight;
                if (segH <= 0f) continue;
                barPaint.setColor(seriesColors.get(s % seriesColors.size()));
                canvas.drawRect(
                        cx - barWidth / 2f,
                        currentBottom - segH,
                        cx + barWidth / 2f,
                        currentBottom,
                        barPaint
                );
                currentBottom -= segH;
            }
            canvas.restore();
        }
    }
}