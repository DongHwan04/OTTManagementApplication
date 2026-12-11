package com.example.ottmanagementapplication;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;

import java.util.Arrays;
import java.util.List;

public class CommunityPostCreateFragment extends Fragment {

    private ImageView ivServiceIcon;
    private TextView tvServiceName;

    private TextView chipCatVideo;
    private TextView chipCatMusic;

    private TextView chipTypeRecommend;
    private TextView chipTypeReview;
    private TextView chipTypeTip;

    private EditText etPostTitle;
    private EditText etPostContent;

    private String selectedServiceName = "넷플릭스";
    @DrawableRes
    private int selectedIconResId = R.drawable.ic_netflix;
    private String selectedCategory = "영상";
    private String selectedPostType = "추천";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_community_post_create, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageButton ibBack = view.findViewById(R.id.ib_post_create_back);
        LinearLayout llServiceSelector = view.findViewById(R.id.ll_create_post_service_selector);
        ivServiceIcon = view.findViewById(R.id.iv_create_post_service_icon);
        tvServiceName = view.findViewById(R.id.tv_create_post_service_name);

        chipCatVideo = view.findViewById(R.id.chip_create_category_video);
        chipCatMusic = view.findViewById(R.id.chip_create_category_music);

        chipTypeRecommend = view.findViewById(R.id.chip_create_type_recommend);
        chipTypeReview = view.findViewById(R.id.chip_create_type_review);
        chipTypeTip = view.findViewById(R.id.chip_create_type_tip);

        etPostTitle = view.findViewById(R.id.et_create_post_title);
        etPostContent = view.findViewById(R.id.et_create_post_content);

        MaterialButton btnCancel = view.findViewById(R.id.btn_cancel_community_post);
        MaterialButton btnSubmit = view.findViewById(R.id.btn_submit_community_post);

        ibBack.setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());
        btnCancel.setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());

        llServiceSelector.setOnClickListener(v -> showServicePickerBottomSheet());

        chipCatVideo.setOnClickListener(v -> selectCategory("영상"));
        chipCatMusic.setOnClickListener(v -> selectCategory("음악"));
        selectCategory(selectedCategory);

        chipTypeRecommend.setOnClickListener(v -> selectPostType("추천"));
        chipTypeReview.setOnClickListener(v -> selectPostType("후기"));
        chipTypeTip.setOnClickListener(v -> selectPostType("팁"));
        selectPostType(selectedPostType);

        btnSubmit.setOnClickListener(v -> submitPost());
    }

    private void showServicePickerBottomSheet() {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(requireContext());
        View sheetView = LayoutInflater.from(requireContext())
                .inflate(R.layout.bottom_sheet_service_icon_picker, null);
        bottomSheetDialog.setContentView(sheetView);

        List<ServiceIconOption> options = Arrays.asList(
                new ServiceIconOption("넷플릭스", "영상", R.drawable.ic_netflix, Color.parseColor("#E50914")),
                new ServiceIconOption("왓챠", "영상", R.drawable.ic_watcha, Color.parseColor("#FF2F6E")),
                new ServiceIconOption("쿠팡플레이", "영상", R.drawable.ic_coupangplay, Color.parseColor("#3182F6")),
                new ServiceIconOption("디즈니+", "영상", R.drawable.ic_disneyplus, Color.parseColor("#4DD0B1")),
                new ServiceIconOption("라프텔", "영상", R.drawable.ic_laftel, Color.parseColor("#8E7CC3")),
                new ServiceIconOption("유튜브", "영상", R.drawable.ic_youtube, Color.parseColor("#FF0000")),
                new ServiceIconOption("지니뮤직", "음악", R.drawable.ic_genie, Color.parseColor("#48B84E"))
        );

        RecyclerView rvIcons = sheetView.findViewById(R.id.rv_service_icon_options);
        ServiceIconPickerAdapter adapter = new ServiceIconPickerAdapter(
                options,
                selectedIconResId,
                selected -> {
                    selectedServiceName = selected.getDefaultName();
                    selectedIconResId = selected.getIconResId();

                    ivServiceIcon.setImageResource(selectedIconResId);
                    tvServiceName.setText(selectedServiceName);
                    selectCategory(selected.getDefaultCategory());

                    bottomSheetDialog.dismiss();
                }
        );
        rvIcons.setAdapter(adapter);
        bottomSheetDialog.show();
    }

    private void selectCategory(String category) {
        selectedCategory = category;
        updateChipStyle(chipCatVideo, "영상".equals(category), "#4DD0B1");
        updateChipStyle(chipCatMusic, "음악".equals(category), "#4DD0B1");
    }

    private void selectPostType(String postType) {
        selectedPostType = postType;
        updateChipStyle(chipTypeRecommend, "추천".equals(postType), "#3182F6");
        updateChipStyle(chipTypeReview, "후기".equals(postType), "#3182F6");
        updateChipStyle(chipTypeTip, "팁".equals(postType), "#3182F6");
    }

    private void updateChipStyle(TextView chip, boolean isSelected, String activeBgHex) {
        ViewCompat.setBackgroundTintList(
                chip,
                ColorStateList.valueOf(Color.parseColor(isSelected ? activeBgHex : "#333333"))
        );
        chip.setTextColor(isSelected ? Color.WHITE : Color.parseColor("#8B95A1"));
    }

    private void submitPost() {
        String title = etPostTitle.getText().toString().trim();
        String content = etPostContent.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            Toast.makeText(requireContext(), "게시글 제목을 입력해주세요.", Toast.LENGTH_SHORT).show();
            etPostTitle.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(content)) {
            Toast.makeText(requireContext(), "게시글 내용을 입력해주세요.", Toast.LENGTH_SHORT).show();
            etPostContent.requestFocus();
            return;
        }

        // TODO: [백엔드/프론트엔드 담당자 영역] UserCurrent에서 현재 로그인 사용자 태그 조회 및 서버 POST 연동
        String currentUserTag = "#0000";

        CommunityPost newPost = new CommunityPost(
                String.valueOf(System.currentTimeMillis()),
                selectedCategory,
                selectedPostType,
                selectedServiceName,
                selectedIconResId,
                title,
                content,
                currentUserTag
        );
        CommunityRepository.addPost(newPost);

        Toast.makeText(requireContext(), "게시글이 등록되었습니다.", Toast.LENGTH_SHORT).show();
        NavHostFragment.findNavController(this).popBackStack();
    }
}