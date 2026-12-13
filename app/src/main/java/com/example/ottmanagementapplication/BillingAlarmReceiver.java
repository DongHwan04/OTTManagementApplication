package com.example.ottmanagementapplication;

import android.Manifest;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class BillingAlarmReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "billing_day";
    private static final int ALARM_REQUEST_CODE = 100;

    public static void schedule(Context context) {
        int userId = UserCurrent.getInstance(context).getUserId();
        android.content.SharedPreferences prefs =
                context.getSharedPreferences("user_setting_prefs", Context.MODE_PRIVATE);

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, prefs.getInt("alarm_hour_" + userId, 13));
        calendar.set(Calendar.MINUTE, prefs.getInt("alarm_minute_" + userId, 0));
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                ALARM_REQUEST_CODE,
                new Intent(context, BillingAlarmReceiver.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
        } else {
            alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent != null && Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            schedule(context);
            return;
        }

        checkAndNotify(context);
        schedule(context);
    }

    private void checkAndNotify(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            int permission = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS);
            if (permission != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        createNotificationChannel(context);

        Intent mainIntent = new Intent(context, MainActivity.class);
        PendingIntent openAppIntent = PendingIntent.getActivity(
                context, 0, mainIntent, PendingIntent.FLAG_IMMUTABLE);

        SubscriptionManager manager = new SubscriptionManager(context);
        List<SubscriptionItem> list = manager.getSubscriptionList();

        // 결제 며칠 전에 알릴지
        int[] daysBefore = {7, 3, 0};

        for (int days : daysBefore) {
            // 오늘로부터 days일 뒤의 날짜
            Calendar target = Calendar.getInstance();
            target.add(Calendar.DAY_OF_MONTH, days);

            int day = target.get(Calendar.DAY_OF_MONTH);
            int month = target.get(Calendar.MONTH) + 1;
            int lastDay = target.getActualMaximum(Calendar.DAY_OF_MONTH);

            for (SubscriptionItem item : list) {
                if (Math.min(item.getPaymentDay(), lastDay) != day) {
                    continue;
                }
                if (item.getBillingMonth() != 0 && item.getBillingMonth() != month) {
                    continue;
                }

                String title;
                String contentText;
                if (days == 0) {
                    title = item.getName() + " 결제일이에요";
                    contentText = String.format(Locale.KOREA, "오늘 %,d원이 결제될 예정입니다.",
                            item.getMonthlyPrice());
                } else {
                    title = item.getName() + " 결제 " + days + "일 전이에요";
                    contentText = String.format(Locale.KOREA, "%d월 %d일에 %,d원이 결제될 예정입니다.",
                            month, day, item.getMonthlyPrice());
                }

                NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(android.R.drawable.ic_popup_reminder)
                        .setContentTitle(title)
                        .setContentText(contentText)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setContentIntent(openAppIntent)
                        .setAutoCancel(true);

                // 7일 전/3일 전/당일 알림이 서로 덮어쓰지 않도록 ID 구분
                int notificationId = (int) item.getId() * 10 + days;
                NotificationManagerCompat.from(context).notify(notificationId, builder.build());
            }
        }
    }

    private void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "결제일 알림",
                    NotificationManager.IMPORTANCE_HIGH
            );
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
}