package com.example.ottmanagementapplication;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class DonutDualChartView extends View {

    private final Paint outerArcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint innerArcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint unitPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF outerRect = new RectF();
    private final RectF innerRect = new RectF();

    private final List<Integer> colors = new ArrayList<>();
    private final List<Float> outerValues = new ArrayList<>(); // 가격 비율
    private final List<Float> innerValues = new ArrayList<>(); // 효율 비율

    private String centerLabel = "평균 효율";
    private String centerNumber = "9,798";
    private String centerUnit = "KRW / h";

    public DonutDualChartView(Context context) {
        super(context);
        init();
    }

    public DonutDualChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public DonutDualChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        float density = getResources().getDisplayMetrics().density;

        outerArcPaint.setStyle(Paint.Style.STROKE);
        outerArcPaint.setStrokeWidth(11f * density);
        outerArcPaint.setStrokeCap(Paint.Cap.BUTT);

        innerArcPaint.setStyle(Paint.Style.STROKE);
        innerArcPaint.setStrokeWidth(8.5f * density);
        innerArcPaint.setStrokeCap(Paint.Cap.BUTT);

        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setColor(Color.parseColor("#E5E8EB"));

        labelPaint.setColor(Color.parseColor("#6B7684"));
        labelPaint.setTextSize(10.5f * density);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        valuePaint.setColor(Color.parseColor("#48B84E"));
        valuePaint.setTextSize(20f * density);
        valuePaint.setTextAlign(Paint.Align.CENTER);
        valuePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        unitPaint.setColor(Color.parseColor("#8B95A1"));
        unitPaint.setTextSize(10f * density);
        unitPaint.setTextAlign(Paint.Align.CENTER);
        unitPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
    }

    public void setChartData(List<Integer> segmentColors, List<Float> priceRatios,
                             List<Float> efficiencyRatios, String label, String number, String unit) {
        colors.clear();
        outerValues.clear();
        innerValues.clear();

        if (segmentColors != null) colors.addAll(segmentColors);
        if (priceRatios != null) outerValues.addAll(priceRatios);
        if (efficiencyRatios != null) innerValues.addAll(efficiencyRatios);

        this.centerLabel = label;
        this.centerNumber = number;
        this.centerUnit = unit;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float density = getResources().getDisplayMetrics().density;
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float maxRadius = Math.min(cx, cy) - (8f * density);

        float outerRadius = maxRadius;
        float innerRadius = maxRadius - (15f * density);

        outerRect.set(cx - outerRadius, cy - outerRadius, cx + outerRadius, cy + outerRadius);
        innerRect.set(cx - innerRadius, cy - innerRadius, cx + innerRadius, cy + innerRadius);

        // 기본 배경 트랙
        trackPaint.setStrokeWidth(outerArcPaint.getStrokeWidth());
        canvas.drawOval(outerRect, trackPaint);
        trackPaint.setStrokeWidth(innerArcPaint.getStrokeWidth());
        canvas.drawOval(innerRect, trackPaint);

        drawRing(canvas, outerRect, outerValues, outerArcPaint);
        drawRing(canvas, innerRect, innerValues, innerArcPaint);

        // 중앙 효율 텍스트
        canvas.drawText(centerLabel, cx, cy - (14f * density), labelPaint);
        canvas.drawText(centerNumber, cx, cy + (7f * density), valuePaint);
        canvas.drawText(centerUnit, cx, cy + (21f * density), unitPaint);
    }

    private void drawRing(Canvas canvas, RectF rect, List<Float> values, Paint paint) {
        float total = 0f;
        for (float v : values) total += v;
        if (total <= 0f) return;

        float startAngle = -90f;
        float gapAngle = values.size() > 1 ? 2.5f : 0f;

        for (int i = 0; i < values.size(); i++) {
            float sweep = (values.get(i) / total) * 360f;
            if (sweep <= 0f) continue;

            paint.setColor(colors.get(i % colors.size()));
            float drawSweep = Math.max(1f, sweep - gapAngle);
            canvas.drawArc(rect, startAngle + (gapAngle / 2f), drawSweep, false, paint);
            startAngle += sweep;
        }
    }
}