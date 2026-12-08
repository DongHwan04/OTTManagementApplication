package com.example.ottmanagementapplication;

import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import java.util.Locale;

public class SettingFragment extends Fragment {

    private static final String PREFS_NAME = "user_setting_prefs";
    private static final String[] RETENTION_OPTIONS = {"3일", "7일", "14일", "30일"};

    private TextView tvProfileName;
    private TextView tvNameValue;
    private TextView tvAlarmTimeValue;
    private TextView tvRetentionValue;
    private TextView tvSoundValue;

    private UserCurrent userCurrent;
    private SharedPreferences settingPrefs;

    private int alarmHour;
    private int alarmMinute;
    private int selectedRetentionIndex;
    private boolean isSoundEnabled;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_setting, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        userCurrent = UserCurrent.getInstance(requireContext());
        settingPrefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        ImageButton btnCalendar = view.findViewById(R.id.btn_setting_calendar);
        FrameLayout btnNotification = view.findViewById(R.id.btn_setting_notification);

        tvProfileName = view.findViewById(R.id.tv_setting_profile_name);
        tvNameValue = view.findViewById(R.id.tv_setting_name_value);
        tvAlarmTimeValue = view.findViewById(R.id.tv_setting_alarm_time_value);
        tvRetentionValue = view.findViewById(R.id.tv_setting_retention_value);
        tvSoundValue = view.findViewById(R.id.tv_setting_sound_value);

        LinearLayout rowName = view.findViewById(R.id.row_setting_name);
        FrameLayout btnLogout = view.findViewById(R.id.btn_setting_logout);
        FrameLayout btnDeleteAccount = view.findViewById(R.id.btn_setting_delete_account);
        LinearLayout rowAlarmTime = view.findViewById(R.id.row_setting_alarm_time);
        LinearLayout rowRetentionPeriod = view.findViewById(R.id.row_setting_retention_period);
        LinearLayout rowSound = view.findViewById(R.id.row_setting_sound);

        // 현재 사용자의 정보를 화면에 표시
        loadUserSettings();

        // 1. 상단 툴바
        btnCalendar.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_setting_to_calendar)
        );
        btnNotification.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_setting_to_notification)
        );

        // 2. 계정 섹션
        rowName.setOnClickListener(v -> showEditNameDialog());
        btnLogout.setOnClickListener(v -> showConfirmDialog(
                "로그아웃",
                "로그아웃하시겠습니까?",
                this::goToLogin
        ));
        btnDeleteAccount.setOnClickListener(v -> showConfirmDialog(
                "계정 삭제",
                "현재 계정의 설정과 구독 내역이 모두 삭제됩니다. 계속하시겠습니까?",
                this::deleteCurrentAccount
        ));

        // 3. 알림 설정
        rowAlarmTime.setOnClickListener(v -> showAlarmTimePicker());
        rowRetentionPeriod.setOnClickListener(v -> showRetentionPeriodDialog());

        // 4. 소리 설정
        rowSound.setOnClickListener(v -> {
            isSoundEnabled = !isSoundEnabled;
            settingPrefs.edit().putBoolean(key("sound"), isSoundEnabled).apply();
            updateSoundText();
        });
    }

    private String key(String name) {
        return name + "_" + userCurrent.getUserId();
    }

    private String getUserName(int userId) {
        return settingPrefs.getString("name_" + userId, "사용자 " + userId);
    }

    private void loadUserSettings() {
        String name = getUserName(userCurrent.getUserId());
        tvProfileName.setText(name);
        tvNameValue.setText(name);

        alarmHour = settingPrefs.getInt(key("alarm_hour"), 13);
        alarmMinute = settingPrefs.getInt(key("alarm_minute"), 0);
        selectedRetentionIndex = settingPrefs.getInt(key("retention"), 1); // 기본값: "7일"
        isSoundEnabled = settingPrefs.getBoolean(key("sound"), true);

        updateAlarmText();
        tvRetentionValue.setText(RETENTION_OPTIONS[selectedRetentionIndex]);
        updateSoundText();
    }

    private void updateAlarmText() {
        tvAlarmTimeValue.setText(String.format(Locale.KOREA, "%02d:%02d", alarmHour, alarmMinute));
    }

    private void updateSoundText() {
        tvSoundValue.setText(isSoundEnabled ? "On" : "Off");
        tvSoundValue.setTextColor(Color.parseColor(isSoundEnabled ? "#4E5968" : "#8B95A1"));
    }

    private void showEditNameDialog() {
        EditText input = new EditText(requireContext());
        input.setText(tvNameValue.getText());
        input.setSelection(input.getText().length());

        new AlertDialog.Builder(requireContext())
                .setTitle("이름 변경")
                .setView(input)
                .setPositiveButton("저장", (dialog, which) -> {
                    String newName = input.getText().toString().trim();
                    if (!newName.isEmpty()) {
                        settingPrefs.edit().putString(key("name"), newName).apply();
                        tvProfileName.setText(newName);
                        tvNameValue.setText(newName);
                    }
                })
                .setNegativeButton("취소", null)
                .show();
    }

    private void deleteCurrentAccount() {
        int deletedId = userCurrent.getUserId();

        settingPrefs.edit()
                .remove(key("name"))
                .remove(key("alarm_hour"))
                .remove(key("alarm_minute"))
                .remove(key("retention"))
                .remove(key("sound"))
                .apply();
        // 현재 계정의 구독 내역 삭제 (계정 전환 전에 호출해야 함)
        new SubscriptionManager(requireContext()).clearCurrentUserData();
        UserMap.removeUser(deletedId);

        // 로그인 정보 삭제
        SharedPreferences accounts = requireContext().getSharedPreferences("accounts", Context.MODE_PRIVATE);
        String loginId = accounts.getString("id_" + deletedId, "");
        accounts.edit()
                .remove("pw_" + loginId)
                .remove("uid_" + loginId)
                .remove("id_" + deletedId)
                .apply();

        Toast.makeText(requireContext(), "계정이 삭제되었습니다.", Toast.LENGTH_SHORT).show();
        goToLogin();
    }

    private void goToLogin() {
        userCurrent.logout();
        startActivity(new Intent(requireContext(), LoginActivity.class));
        requireActivity().finish();
    }

    private void showAlarmTimePicker() {
        new TimePickerDialog(
                requireContext(),
                (view, hourOfDay, minute) -> {
                    alarmHour = hourOfDay;
                    alarmMinute = minute;
                    settingPrefs.edit()
                            .putInt(key("alarm_hour"), alarmHour)
                            .putInt(key("alarm_minute"), alarmMinute)
                            .apply();
                    updateAlarmText();
                },
                alarmHour,
                alarmMinute,
                true
        ).show();
    }

    private void showRetentionPeriodDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("알림 저장 기간 선택")
                .setSingleChoiceItems(RETENTION_OPTIONS, selectedRetentionIndex, (dialog, which) -> {
                    selectedRetentionIndex = which;
                    settingPrefs.edit().putInt(key("retention"), which).apply();
                    tvRetentionValue.setText(RETENTION_OPTIONS[which]);
                    dialog.dismiss();
                })
                .setNegativeButton("취소", null)
                .show();
    }

    private void showConfirmDialog(String title, String message, Runnable onConfirm) {
        new AlertDialog.Builder(requireContext())
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("확인", (dialog, which) -> onConfirm.run())
                .setNegativeButton("취소", null)
                .show();
    }
}