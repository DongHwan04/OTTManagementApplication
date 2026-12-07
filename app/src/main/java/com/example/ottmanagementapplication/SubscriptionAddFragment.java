package com.example.ottmanagementapplication;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.ColorInt;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class SubscriptionAddFragment extends Fragment {

    private MaterialCardView cardIconSelector;
    private ImageView ivSelectedIcon;
    private TextView tvSelectedCategory;
    private EditText etTitle;
    private EditText etPrice;
    private TextView tvCycleMonthly;
    private TextView tvCycleYearly;
    private TextView tvBillingDate;

    // 현재 선택된 기본 아이콘 및 폼 상태 값
    @DrawableRes
    private int selectedIconResId = R.drawable.ic_youtube;
    @ColorInt
    private int selectedChartColor = Color.parseColor("#FF0000");
    @Nullable
    private String selectedCategory = null;
    private String selectedCycle = "월간";
    private int selectedBillingDay = 28;
    private int selectedBillingMonth = 12;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_subscription_add, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        cardIconSelector = view.findViewById(R.id.card_add_icon_selector);
        ivSelectedIcon = view.findViewById(R.id.iv_selected_service_icon);
        LinearLayout llCategorySelector = view.findViewById(R.id.ll_category_selector);
        tvSelectedCategory = view.findViewById(R.id.tv_selected_category);
        etTitle = view.findViewById(R.id.et_subscription_title);
        etPrice = view.findViewById(R.id.et_subscription_price);
        tvCycleMonthly = view.findViewById(R.id.tv_cycle_monthly);
        tvCycleYearly = view.findViewById(R.id.tv_cycle_yearly);
        tvBillingDate = view.findViewById(R.id.tv_billing_date);

        MaterialButton btnCancel = view.findViewById(R.id.btn_cancel_subscription);
        MaterialButton btnAdd = view.findViewById(R.id.btn_add_subscription);

        // 1. 아이콘 카드 클릭 -> 구독 서비스 아이콘 하단 다이얼로그 표시
        cardIconSelector.setOnClickListener(v -> showServiceIconBottomSheet());

        // 2. 카테고리 선택
        llCategorySelector.setOnClickListener(v -> showCategoryDialog());

        // 3. 월간 / 연간 결제 주기 토글
        tvCycleMonthly.setOnClickListener(v -> updateBillingCycle("월간"));
        tvCycleYearly.setOnClickListener(v -> updateBillingCycle("연간"));

        // 4. 지출 일자 선택
        tvBillingDate.setOnClickListener(v -> showBillingDatePicker());

        // 5. 취소 / 등록하기 버튼
        btnCancel.setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());
        btnAdd.setOnClickListener(v -> submitNewSubscription());
    }

    private void showServiceIconBottomSheet() {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(requireContext());
        View sheetView = LayoutInflater.from(requireContext())
                .inflate(R.layout.bottom_sheet_service_icon_picker, null);
        bottomSheetDialog.setContentView(sheetView);

        // UI 다이얼로그 동작 검증용 단일 더미 아이템
        // TODO: [시스템 담당자 영역] DB 마스터 테이블에서 전체 서비스 아이콘 목록 조회로 교체
        List<ServiceIconOption> iconOptions = Collections.singletonList(
                new ServiceIconOption(
                        "유튜브",
                        "영상",
                        R.drawable.ic_youtube,
                        Color.parseColor("#FF0000")
                )
        );

        RecyclerView rvIcons = sheetView.findViewById(R.id.rv_service_icon_options);
        ServiceIconPickerAdapter adapter = new ServiceIconPickerAdapter(
                iconOptions,
                selectedIconResId,
                selectedOption -> {
                    selectedIconResId = selectedOption.getIconResId();
                    selectedChartColor = selectedOption.getChartColor();

                    cardIconSelector.setCardBackgroundColor(Color.WHITE);
                    ivSelectedIcon.setImageResource(selectedIconResId);

                    if (TextUtils.isEmpty(etTitle.getText().toString().trim())) {
                        etTitle.setText(selectedOption.getDefaultName());
                        etTitle.setSelection(etTitle.getText().length());
                    }
                    if (selectedCategory == null) {
                        applyCategorySelection(selectedOption.getDefaultCategory());
                    }

                    bottomSheetDialog.dismiss();
                }
        );
        rvIcons.setAdapter(adapter);
        bottomSheetDialog.show();
    }

    private void showCategoryDialog() {
        final String[] categories = {"영상", "음악"};
        new AlertDialog.Builder(requireContext())
                .setTitle("카테고리 선택")
                .setItems(categories, (dialog, which) -> applyCategorySelection(categories[which]))
                .show();
    }

    private void applyCategorySelection(String category) {
        selectedCategory = category;
        tvSelectedCategory.setText(category);
        tvSelectedCategory.setTextColor(Color.parseColor("#191F28"));
    }

    private void updateBillingCycle(String cycle) {
        selectedCycle = cycle;
        boolean isMonthly = "월간".equals(cycle);

        ViewCompat.setBackgroundTintList(
                tvCycleMonthly,
                ColorStateList.valueOf(Color.parseColor(isMonthly ? "#232A5C" : "#BDBDBD"))
        );
        ViewCompat.setBackgroundTintList(
                tvCycleYearly,
                ColorStateList.valueOf(Color.parseColor(!isMonthly ? "#232A5C" : "#BDBDBD"))
        );

        if (!TextUtils.isEmpty(tvBillingDate.getText())) {
            refreshBillingDateText();
        }
    }

    private void showBillingDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(
                requireContext(),
                (datePicker, year, month, dayOfMonth) -> {
                    selectedBillingMonth = month + 1;
                    selectedBillingDay = dayOfMonth;
                    refreshBillingDateText();
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void refreshBillingDateText() {
        if ("월간".equals(selectedCycle)) {
            tvBillingDate.setText(String.format(Locale.KOREA, "매월 %d일", selectedBillingDay));
        } else {
            tvBillingDate.setText(String.format(Locale.KOREA, "매년 %d월 %d일", selectedBillingMonth, selectedBillingDay));
        }
        tvBillingDate.setTextColor(Color.parseColor("#191F28"));
    }

    private void submitNewSubscription() {
        String title = etTitle.getText().toString().trim();
        String priceText = etPrice.getText().toString().trim().replace(",", "");

        if (title.isEmpty()) {
            Toast.makeText(requireContext(), "서비스 이름을 입력해주세요.", Toast.LENGTH_SHORT).show();
            etTitle.requestFocus();
            return;
        }
        if (priceText.isEmpty()) {
            Toast.makeText(requireContext(), "구독 금액을 입력해주세요.", Toast.LENGTH_SHORT).show();
            etPrice.requestFocus();
            return;
        }

        int rawPrice;
        try {
            rawPrice = Integer.parseInt(priceText);
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "올바른 금액을 입력해주세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        int monthlyPrice = "연간".equals(selectedCycle) ? Math.round(rawPrice / 12f) : rawPrice;
        String category = selectedCategory != null ? selectedCategory : "영상";

        // 시스템 디자이너의 SubscriptionItem 모델 규격으로 객체만 생성
        SubscriptionItem newItem = new SubscriptionItem(
                System.currentTimeMillis(),
                title,
                category,
                monthlyPrice,
                selectedBillingDay,
                selectedChartColor
        );

        // TODO: [시스템 담당자 영역] 생성된 newItem을 DB(SubscriptionManager 등)에 저장

        Toast.makeText(requireContext(), title + " 구독이 등록되었습니다.", Toast.LENGTH_SHORT).show();
        NavHostFragment.findNavController(this).popBackStack();
    }
}