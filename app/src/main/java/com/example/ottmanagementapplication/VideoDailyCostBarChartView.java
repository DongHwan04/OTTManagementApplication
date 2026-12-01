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

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class VideoDailyCostBarChartView extends View {

    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint baselinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tickPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barDayPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barPercentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint emptyTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path clipPath = new Path();
    private final RectF barClipRect = new RectF();
    private final NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.KOREA);

    private final List<SubscriptionStatItem> videoItems = new ArrayList<>();
    private int daysInMonth = 31;

    public VideoDailyCostBarChartView(Context context) {
        super(context);
        init();
    }

    public VideoDailyCostBarChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public VideoDailyCostBarChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        float density = getResources().getDisplayMetrics().density;

        gridPaint.setColor(Color.parseColor("#E5E8EB"));
        gridPaint.setStrokeWidth(1f * density);

        baselinePaint.setColor(Color.parseColor("#CBD2D9"));
        baselinePaint.setStrokeWidth(1.2f * density);

        tickPaint.setColor(Color.parseColor("#D1D6DB"));
        tickPaint.setStrokeWidth(1f * density);

        axisTextPaint.setColor(Color.parseColor("#8B95A1"));
        axisTextPaint.setTextSize(10.5f * density);
        axisTextPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        barPaint.setStyle(Paint.Style.FILL);

        barDayPaint.setColor(Color.parseColor("#191F28"));
        barDayPaint.setTextSize(10f * density);
        barDayPaint.setTextAlign(Paint.Align.CENTER);
        barDayPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        barPercentPaint.setColor(Color.parseColor("#6B7684"));
        barPercentPaint.setTextSize(9.5f * density);
        barPercentPaint.setTextAlign(Paint.Align.CENTER);

        emptyTextPaint.setColor(Color.parseColor("#8B95A1"));
        emptyTextPaint.setTextSize(13f * density);
        emptyTextPaint.setTextAlign(Paint.Align.CENTER);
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
        float density = getResources().getDisplayMetrics().density;

        if (videoItems.isEmpty()) {
            canvas.drawText("등록된 영상 구독 서비스가 없습니다.", getWidth() / 2f, getHeight() / 2f, emptyTextPaint);
            return;
        }

        float leftPad = 14f * density;
        float rightPad = 42f * density;
        float topPad = 26f * density;
        float bottomPad = 24f * density;

        float chartLeft = leftPad;
        float chartRight = getWidth() - rightPad;
        float chartTop = topPad;
        float chartBottom = getHeight() - bottomPad;
        float chartWidth = chartRight - chartLeft;
        float chartHeight = chartBottom - chartTop;
        if (chartWidth <= 0 || chartHeight <= 0) return;

        // 1. 일자별 결제 항목 그룹화 및 최대 금액/전체 금액 산출
        Map<Integer, List<SubscriptionStatItem>> dayMap = new LinkedHashMap<>();
        int totalMonthlyFee = 0;
        for (SubscriptionStatItem item : videoItems) {
            int day = Math.max(1, Math.min(daysInMonth, item.getBillingDay()));
            dayMap.computeIfAbsent(day, k -> new ArrayList<>()).add(item);
            totalMonthlyFee += item.getMonthlyFeeKrw();
        }

        int maxDayFee = 1;
        for (List<SubscriptionStatItem> list : dayMap.values()) {
            int sum = 0;
            for (SubscriptionStatItem s : list) sum += s.getMonthlyFeeKrw();
            if (sum > maxDayFee) maxDayFee = sum;
        }
        // 상단 여백 확보를 위해 Y축 최댓값을 만원 단위로 올림
        float scaleMax = (float) (Math.ceil(maxDayFee / 5000.0) * 5000.0);
        if (scaleMax <= 0) scaleMax = 15000f;

        // 2. 가로 보조선 및 우측 금액 눈금
        float midY = chartTop + (chartHeight / 2f);
        canvas.drawLine(chartLeft, chartTop, chartRight, chartTop, gridPaint);
        canvas.drawLine(chartLeft, midY, chartRight, midY, gridPaint);
        canvas.drawLine(chartLeft, chartBottom, chartRight, chartBottom, baselinePaint);

        axisTextPaint.setTextAlign(Paint.Align.LEFT);
        canvas.drawText(formatCompactKrw((int) scaleMax), chartRight + 6f * density, chartTop + 4f * density, axisTextPaint);
        canvas.drawText(formatCompactKrw((int) (scaleMax / 2f)), chartRight + 6f * density, midY + 4f * density, axisTextPaint);

        // 3. 1일~31일 X축 눈금 및 주요 일자 라벨
        float dayStep = chartWidth / (daysInMonth - 1);
        axisTextPaint.setTextAlign(Paint.Align.CENTER);

        for (int day = 1; day <= daysInMonth; day++) {
            float x = chartLeft + (day - 1) * dayStep;
            boolean isMajorDay = (day == 1 || day % 5 == 0);
            float tickH = isMajorDay ? 5f * density : 2.5f * density;
            canvas.drawLine(x, chartBottom, x, chartBottom + tickH, tickPaint);

            if (isMajorDay) {
                canvas.drawText(day + "일", x, getHeight() - 5f * density, axisTextPaint);
            }
        }

        // 4. 결제일별 세로 막대 렌더링
        float barWidth = Math.max(10f * density, Math.min(18f * density, dayStep * 1.45f));
        float cornerRadius = 4f * density;

        for (Map.Entry<Integer, List<SubscriptionStatItem>> entry : dayMap.entrySet()) {
            int day = entry.getKey();
            List<SubscriptionStatItem> dayServices = entry.getValue();

            int dayTotalFee = 0;
            for (SubscriptionStatItem s : dayServices) dayTotalFee += s.getMonthlyFeeKrw();

            float cx = chartLeft + (day - 1) * dayStep;
            float totalBarHeight = Math.max(8f * density, (dayTotalFee / scaleMax) * chartHeight);
            float barTop = chartBottom - totalBarHeight;

            // 상단 둥근 모서리 클리핑
            clipPath.reset();
            barClipRect.set(cx - barWidth / 2f, barTop, cx + barWidth / 2f, chartBottom);
            float[] radii = {cornerRadius, cornerRadius, cornerRadius, cornerRadius, 0f, 0f, 0f, 0f};
            clipPath.addRoundRect(barClipRect, radii, Path.Direction.CW);

            canvas.save();
            canvas.clipPath(clipPath);

            float currentBottom = chartBottom;
            for (SubscriptionStatItem s : dayServices) {
                float segHeight = (s.getMonthlyFeeKrw() / (float) dayTotalFee) * totalBarHeight;
                barPaint.setColor(s.getMainChartColor());
                canvas.drawRect(
                        cx - barWidth / 2f,
                        currentBottom - segHeight,
                        cx + barWidth / 2f,
                        currentBottom,
                        barPaint
                );
                currentBottom -= segHeight;
            }
            canvas.restore();

            // 막대 상단 결제일 & 비율(%) 표시
            int ratioPct = totalMonthlyFee > 0 ? Math.round((dayTotalFee * 100f) / totalMonthlyFee) : 0;
            canvas.drawText(ratioPct + "%", cx, barTop - 13f * density, barPercentPaint);
            canvas.drawText(day + "일", cx, barTop - 3f * density, barDayPaint);
        }
    }

    private String formatCompactKrw(int amount) {
        if (amount >= 10000) {
            float man = amount / 10000f;
            return (man % 1f == 0f)
                    ? ((int) man) + "만"
                    : String.format(Locale.KOREA, "%.1f만", man);
        }
        return numberFormat.format(amount);
    }
}