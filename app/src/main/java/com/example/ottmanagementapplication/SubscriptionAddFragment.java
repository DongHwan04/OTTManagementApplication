package com.example.ottmanagementapplication;

import android.app.DatePickerDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.card.MaterialCardView;

import java.util.Calendar;
import java.util.Locale;

public class SubscriptionAddFragment extends Fragment {

    private MaterialCardView cardIconSelector;
    private ImageView ivSelectedServiceIcon;
    private LinearLayout llCategorySelector;
    private TextView tvSelectedCategory;
    private EditText etSubscriptionTitle;
    private EditText etSubscriptionPrice;
    private TextView tvCycleMonthly;
    private TextView tvCycleYearly;
    private TextView tvBillingDate;
    private EditText etSubscriptionMemo;
    private Button btnCancelSubscription;
    private Button btnAddSubscription;

    private SubscriptionManager subscriptionManager;
    private String billingCycle = "MONTHLY";
    private String selectedCategory = "영상";
    private int selectedPaymentDay = 1;

    public SubscriptionAddFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_subscription_add, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        subscriptionManager = new SubscriptionManager(requireContext());

        cardIconSelector = view.findViewById(R.id.card_add_icon_selector);
        ivSelectedServiceIcon = view.findViewById(R.id.iv_selected_service_icon);
        llCategorySelector = view.findViewById(R.id.ll_category_selector);
        tvSelectedCategory = view.findViewById(R.id.tv_selected_category);
        etSubscriptionTitle = view.findViewById(R.id.et_subscription_title);
        etSubscriptionPrice = view.findViewById(R.id.et_subscription_price);
        tvCycleMonthly = view.findViewById(R.id.tv_cycle_monthly);
        tvCycleYearly = view.findViewById(R.id.tv_cycle_yearly);
        tvBillingDate = view.findViewById(R.id.tv_billing_date);
        etSubscriptionMemo = view.findViewById(R.id.et_subscription_memo);
        btnCancelSubscription = view.findViewById(R.id.btn_cancel_subscription);
        btnAddSubscription = view.findViewById(R.id.btn_add_subscription);

        initCategory();
        initCycle();
        initDatePicker();
        initButtons();
    }

    private void initCategory() {
        String[] categories = {"영상", "음악"};

        llCategorySelector.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
            builder.setTitle("카테고리 선택");
            builder.setItems(categories, (dialog, selected) -> {
                selectedCategory = categories[selected];
                tvSelectedCategory.setText(selectedCategory);
            });
            builder.show();
        });
    }

    private void initCycle() {
        updateCycleUI();

        tvCycleMonthly.setOnClickListener(v -> {
            billingCycle = "MONTHLY";
            updateCycleUI();
        });

        tvCycleYearly.setOnClickListener(v -> {
            billingCycle = "YEARLY";
            updateCycleUI();
        });
    }

    private void updateCycleUI() {
        int activeColor = Color.parseColor("#232A5C");
        int inactiveColor = Color.parseColor("#BDBDBD");

        if (billingCycle.equals("MONTHLY")) {
            ViewCompat.setBackgroundTintList(tvCycleMonthly, ColorStateList.valueOf(activeColor));
            ViewCompat.setBackgroundTintList(tvCycleYearly, ColorStateList.valueOf(inactiveColor));
        } else {
            ViewCompat.setBackgroundTintList(tvCycleMonthly, ColorStateList.valueOf(inactiveColor));
            ViewCompat.setBackgroundTintList(tvCycleYearly, ColorStateList.valueOf(activeColor));
        }
    }

    private void initDatePicker() {
        tvBillingDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            int year = cal.get(Calendar.YEAR);
            int month = cal.get(Calendar.MONTH);
            int day = cal.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog dialog = new DatePickerDialog(requireContext(), (datePicker, y, m, d) -> {
                selectedPaymentDay = d;
                tvBillingDate.setText(String.format(Locale.KOREA, "매월 %d일", d));
            }, year, month, day);
            dialog.show();
        });
    }

    private void initButtons() {
        btnCancelSubscription.setOnClickListener(v ->
                NavHostFragment.findNavController(this).popBackStack());

        btnAddSubscription.setOnClickListener(v -> saveData());
    }

    private void saveData() {
        String name = etSubscriptionTitle.getText().toString().trim();
        String priceText = etSubscriptionPrice.getText().toString().trim();

        if (name.isEmpty()) {
            etSubscriptionTitle.setError("서비스 이름을 입력하세요");
            etSubscriptionTitle.requestFocus();
            return;
        }

        if (priceText.isEmpty()) {
            etSubscriptionPrice.setError("금액을 입력하세요");
            etSubscriptionPrice.requestFocus();
            return;
        }

        boolean isNumber = true;
        for (int i = 0; i < priceText.length(); i++) {
            if (!Character.isDigit(priceText.charAt(i))) {
                isNumber = false;
                break;
            }
        }
        if (!isNumber) {
            etSubscriptionPrice.setError("숫자만 입력하세요");
            etSubscriptionPrice.requestFocus();
            return;
        }

        int price = Integer.parseInt(priceText);
        if (price <= 0) {
            etSubscriptionPrice.setError("0보다 큰 금액을 입력하세요");
            etSubscriptionPrice.requestFocus();
            return;
        }

        int monthlyPrice;
        if (billingCycle.equals("YEARLY")) {
            monthlyPrice = Math.round(price / 12f);
        } else {
            monthlyPrice = price;
        }

        subscriptionManager.addSubscription(name, selectedCategory, monthlyPrice, selectedPaymentDay);

        Toast.makeText(requireContext(), "등록 완료", Toast.LENGTH_SHORT).show();
        NavHostFragment.findNavController(this).popBackStack();
    }
}