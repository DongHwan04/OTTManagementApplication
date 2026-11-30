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

public class EfficiencyDeltaBarChartView extends View {

    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint monthTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint deltaLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path barPath = new Path();
    private final RectF barRect = new RectF();

    private final String[] months = {"7월", "8월", "9월", "10월"};
    // 7월~10월 효율 증감률 (%)
    private float[] deltas = {24f, -36f, -20f, 42f};

    public EfficiencyDeltaBarChartView(Context context) {
        super(context);
        init();
    }

    public EfficiencyDeltaBarChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public EfficiencyDeltaBarChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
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

        deltaLabelPaint.setTextSize(10f * density);
        deltaLabelPaint.setTextAlign(Paint.Align.CENTER);
        deltaLabelPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        barPaint.setStyle(Paint.Style.FILL);
    }

    public void setDeltas(float[] monthDeltas) {
        if (monthDeltas != null && monthDeltas.length == 4) {
            this.deltas = monthDeltas;
            invalidate();
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float density = getResources().getDisplayMetrics().density;
        float topPad = 16f * density;
        float bottomPad = 26f * density;
        float leftPad = 8f * density;
        float rightAxisWidth = 34f * density;

        float chartRight = getWidth() - rightAxisWidth;
        float chartBottom = getHeight() - bottomPad;
        float zeroY = topPad + (chartBottom - topPad) * 0.56f;
        float upMaxHeight = zeroY - topPad;
        float downMaxHeight = chartBottom - zeroY;

        canvas.drawLine(leftPad, topPad, chartRight, topPad, gridPaint);
        canvas.drawLine(leftPad, zeroY, chartRight, zeroY, gridPaint);
        canvas.drawLine(leftPad, chartBottom, chartRight, chartBottom, gridPaint);

        canvas.drawText("+100", chartRight + 4f * density, topPad + 4f * density, axisTextPaint);
        canvas.drawText("0", chartRight + 8f * density, zeroY + 4f * density, axisTextPaint);

        float colWidth = (chartRight - leftPad) / months.length;
        float barWidth = Math.min(22f * density, colWidth * 0.42f);
        float radius = barWidth / 2f;

        for (int i = 0; i < months.length; i++) {
            float cx = leftPad + colWidth * (i + 0.5f);
            canvas.drawText(months[i], cx, getHeight() - 6f * density, monthTextPaint);

            float delta = deltas[i];
            barPath.reset();

            if (delta >= 0) {
                float h = Math.min(upMaxHeight, (delta / 100f) * upMaxHeight);
                barPaint.setColor(Color.parseColor("#48B84E"));
                deltaLabelPaint.setColor(Color.parseColor("#48B84E"));

                barRect.set(cx - barWidth / 2f, zeroY - h, cx + barWidth / 2f, zeroY);
                float[] radii = {radius, radius, radius, radius, 0f, 0f, 0f, 0f};
                barPath.addRoundRect(barRect, radii, Path.Direction.CW);
                canvas.drawPath(barPath, barPaint);
                canvas.drawText("+" + Math.round(delta) + "%", cx, zeroY - h - 4f * density, deltaLabelPaint);
            } else {
                float h = Math.min(downMaxHeight, (Math.abs(delta) / 100f) * downMaxHeight);
                barPaint.setColor(Color.parseColor("#D9534F"));
                deltaLabelPaint.setColor(Color.parseColor("#D9534F"));

                barRect.set(cx - barWidth / 2f, zeroY, cx + barWidth / 2f, zeroY + h);
                float[] radii = {0f, 0f, 0f, 0f, radius, radius, radius, radius};
                barPath.addRoundRect(barRect, radii, Path.Direction.CW);
                canvas.drawPath(barPath, barPaint);
                canvas.drawText(Math.round(delta) + "%", cx, zeroY + h + 11f * density, deltaLabelPaint);
            }
        }
    }
}