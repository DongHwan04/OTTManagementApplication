package com.example.ottmanagementapplication;

import android.app.AppOpsManager;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Process;
import android.provider.Settings;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class UsageStatsHelper {

    public static boolean hasPermission(Context context) {
        AppOpsManager appOps = (AppOpsManager) context.getSystemService(Context.APP_OPS_SERVICE);
        if (appOps == null) return false;

        int mode = appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.getPackageName()
        );
        return mode == AppOpsManager.MODE_ALLOWED;
    }

    public static void openPermissionSettings(Context context) {
        Intent intent = new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    public static Map<String, Long> getMonthUsage(Context context, int year, int month) {
        Map<String, Long> result = new HashMap<>();
        UsageStatsManager manager =
                (UsageStatsManager) context.getSystemService(Context.USAGE_STATS_SERVICE);
        if (manager == null) return result;

        Calendar cal = Calendar.getInstance();
        cal.set(year, month - 1, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long startTime = cal.getTimeInMillis();
        cal.add(Calendar.MONTH, 1);
        long endTime = Math.min(cal.getTimeInMillis(), System.currentTimeMillis());

        Map<String, UsageStats> statsMap = manager.queryAndAggregateUsageStats(startTime, endTime);
        if (statsMap == null) return result;

        for (Map.Entry<String, UsageStats> entry : statsMap.entrySet()) {
            UsageStats stats = entry.getValue();
            if (stats == null) continue;

            long time = stats.getTotalTimeInForeground();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                time = Math.max(time, stats.getTotalTimeForegroundServiceUsed());
            }
            result.put(entry.getKey(), time);
        }
        return result;
    }
}