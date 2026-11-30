package com.example.ottmanagementapplication;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;

import java.text.NumberFormat;
import java.util.Locale;

public class IndividualTrendLineChartView extends View {

    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint outerPointPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint innerPointPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valueTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint monthTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path linePath = new Path();
    private final Path fillPath = new Path();
    private final NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.KOREA);

    private final String[] months = {"7월", "8월", "9월", "10월"};
    private float[] values = {20f, 14f, 18f, 24f};
    @ColorInt
    private int accentColor = Color.parseColor("#48B84E");
    private String unitSuffix = "h";

    public IndividualTrendLineChartView(Context context) {
        super(context);
        init();
    }

    public IndividualTrendLineChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public IndividualTrendLineChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        float density = getResources().getDisplayMetrics().density;

        gridPaint.setColor(Color.parseColor("#E5E8EB"));
        gridPaint.setStrokeWidth(1f * density);
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setPathEffect(new DashPathEffect(new float[]{4f * density, 4f * density}, 0f));

        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(2.6f * density);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeJoin(Paint.Join.ROUND);

        fillPaint.setStyle(Paint.Style.FILL);

        outerPointPaint.setStyle(Paint.Style.FILL);
        innerPointPaint.setStyle(Paint.Style.FILL);
        innerPointPaint.setColor(Color.WHITE);

        valueTextPaint.setColor(Color.parseColor("#191F28"));
        valueTextPaint.setTextSize(11f * density);
        valueTextPaint.setTextAlign(Paint.Align.CENTER);
        valueTextPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        monthTextPaint.setColor(Color.parseColor("#6B7684"));
        monthTextPaint.setTextSize(11.5f * density);
        monthTextPaint.setTextAlign(Paint.Align.CENTER);
        monthTextPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
    }

    public void setTrendData(float[] monthValues, @ColorInt int serviceColor, String unitSuffix) {
        if (monthValues != null && monthValues.length == 4) {
            this.values = monthValues;
        }
        this.accentColor = serviceColor;
        this.unitSuffix = unitSuffix != null ? unitSuffix : "";
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (values == null || values.length < 2) return;

        float density = getResources().getDisplayMetrics().density;
        float leftPad = 24f * density;
        float rightPad = 24f * density;
        float topPad = 24f * density;
        float bottomPad = 26f * density;

        float chartLeft = leftPad;
        float chartRight = getWidth() - rightPad;
        float chartTop = topPad;
        float chartBottom = getHeight() - bottomPad;
        float chartWidth = chartRight - chartLeft;
        float chartHeight = chartBottom - chartTop;
        if (chartWidth <= 0 || chartHeight <= 0) return;

        // 1. 가로 점선 가이드 (상단, 중단, 하단 기준선)
        float midY = chartTop + (chartHeight / 2f);
        canvas.drawLine(chartLeft - 8f * density, chartTop, chartRight + 8f * density, chartTop, gridPaint);
        canvas.drawLine(chartLeft - 8f * density, midY, chartRight + 8f * density, midY, gridPaint);

        Paint baseLinePaint = new Paint(gridPaint);
        baseLinePaint.setPathEffect(null);
        canvas.drawLine(chartLeft - 8f * density, chartBottom, chartRight + 8f * density, chartBottom, baseLinePaint);

        // 2. 최소/최대값 기준 Y 좌표 정규화 (위아래 여유 15% 확보)
        float minVal = Float.MAX_VALUE;
        float maxVal = Float.MIN_VALUE;
        for (float v : values) {
            if (v < minVal) minVal = v;
            if (v > maxVal) maxVal = v;
        }
        if (Math.abs(maxVal - minVal) < 0.001f) {
            minVal = Math.max(0f, minVal - 10f);
            maxVal = maxVal + 10f;
        } else {
            float margin = (maxVal - minVal) * 0.18f;
            minVal = Math.max(0f, minVal - margin);
            maxVal = maxVal + margin;
        }

        int count = values.length;
        float stepX = chartWidth / (count - 1);
        float[] px = new float[count];
        float[] py = new float[count];

        for (int i = 0; i < count; i++) {
            px[i] = chartLeft + (stepX * i);
            float ratio = (values[i] - minVal) / (maxVal - minVal);
            py[i] = chartBottom - (ratio * chartHeight);
        }

        // 3. 추이 선 & 하단 반투명 그라데이션 채우기
        linePath.reset();
        fillPath.reset();

        linePath.moveTo(px[0], py[0]);
        fillPath.moveTo(px[0], chartBottom);
        fillPath.lineTo(px[0], py[0]);

        for (int i = 1; i < count; i++) {
            linePath.lineTo(px[i], py[i]);
            fillPath.lineTo(px[i], py[i]);
        }
        fillPath.lineTo(px[count - 1], chartBottom);
        fillPath.close();

        int topFillColor = Color.argb(56, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor));
        int bottomFillColor = Color.argb(0, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor));
        fillPaint.setShader(new LinearGradient(
                0f, chartTop, 0f, chartBottom,
                topFillColor, bottomFillColor,
                Shader.TileMode.CLAMP
        ));
        canvas.drawPath(fillPath, fillPaint);

        linePaint.setColor(accentColor);
        canvas.drawPath(linePath, linePaint);

        // 4. 포인트 원형 마커 + 상단 수치 라벨 + 하단 월 텍스트
        float outerRadius = 5f * density;
        float innerRadius = 2.4f * density;
        outerPointPaint.setColor(accentColor);

        for (int i = 0; i < count; i++) {
            // 마지막 월(10월)은 강조 표시
            boolean isLatest = (i == count - 1);
            float rOuter = isLatest ? outerRadius * 1.2f : outerRadius;
            float rInner = isLatest ? innerRadius * 1.2f : innerRadius;

            canvas.drawCircle(px[i], py[i], rOuter, outerPointPaint);
            canvas.drawCircle(px[i], py[i], rInner, innerPointPaint);

            String labelText = numberFormat.format(Math.round(values[i])) + unitSuffix;
            valueTextPaint.setColor(isLatest ? accentColor : Color.parseColor("#333D4B"));
            canvas.drawText(labelText, px[i], py[i] - (9f * density), valueTextPaint);

            monthTextPaint.setColor(isLatest ? Color.parseColor("#191F28") : Color.parseColor("#8B95A1"));
            canvas.drawText(months[i], px[i], getHeight() - (6f * density), monthTextPaint);
        }
    }
}