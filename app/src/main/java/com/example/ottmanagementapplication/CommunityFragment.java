package com.example.ottmanagementapplication;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CommunityFragment extends Fragment {

    private final Map<String, TextView> typeChipMap = new LinkedHashMap<>();

    private CommunityAdapter adapter;
    private TextView tvEmpty;

    @Nullable
    private String selectedServiceCategory = null;
    private String selectedPostType = "전체";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_community, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageButton btnCalendar = view.findViewById(R.id.btn_community_calendar);
        FrameLayout btnNotification = view.findViewById(R.id.btn_community_notification);
        tvEmpty = view.findViewById(R.id.tv_community_empty);
        RecyclerView rvPosts = view.findViewById(R.id.rv_community_posts);

        btnCalendar.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_to_calendar)
        );
        btnNotification.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_community_to_notification)
        );

        View fabWrite = view.findViewById(R.id.fab_community_write);
        if (fabWrite != null) {
            fabWrite.setOnClickListener(v ->
                    NavHostFragment.findNavController(this).navigate(R.id.action_community_to_post_add)
            );
        }

        adapter = new CommunityAdapter((post, position) -> {
            Bundle bundle = new Bundle();
            bundle.putString(CommunityDetailFragment.ARG_POST_ID, post.getId());
            bundle.putString(CommunityDetailFragment.ARG_SERVICE_NAME, post.getServiceName());
            bundle.putString(CommunityDetailFragment.ARG_SERVICE_CATEGORY, post.getServiceCategory());
            bundle.putString(CommunityDetailFragment.ARG_POST_TYPE, post.getPostType());
            bundle.putString(CommunityDetailFragment.ARG_USER_TAG, post.getUserTag());
            bundle.putString(CommunityDetailFragment.ARG_TITLE, post.getTitle());
            bundle.putString(CommunityDetailFragment.ARG_CONTENT, post.getContent());
            bundle.putInt(CommunityDetailFragment.ARG_LIKE_COUNT, post.getLikeCount());
            bundle.putInt(CommunityDetailFragment.ARG_DISLIKE_COUNT, post.getDislikeCount());
            bundle.putInt("arg_service_icon_res_id", post.getServiceIconResId());

            NavHostFragment.findNavController(this).navigate(R.id.communityDetailFragment, bundle);
        });
        rvPosts.setAdapter(adapter);

        View filterBar = view.findViewById(R.id.include_category_filter);
        new CategoryFilterHelper(filterBar, category -> {
            selectedServiceCategory = category;
            applyCombinedFilter();
        });

        setupPostTypeChips(view);
        applyCombinedFilter();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (adapter != null) {
            applyCombinedFilter();
        }
    }

    private void setupPostTypeChips(View root) {
        typeChipMap.clear();
        typeChipMap.put("전체", root.findViewById(R.id.tv_type_all));
        typeChipMap.put("추천", root.findViewById(R.id.tv_type_recommend));
        typeChipMap.put("후기", root.findViewById(R.id.tv_type_review));
        typeChipMap.put("팁", root.findViewById(R.id.tv_type_tip));

        bindTypeChip(root.findViewById(R.id.chip_type_all), "전체");
        bindTypeChip(root.findViewById(R.id.chip_type_recommend), "추천");
        bindTypeChip(root.findViewById(R.id.chip_type_review), "후기");
        bindTypeChip(root.findViewById(R.id.chip_type_tip), "팁");
    }

    private void bindTypeChip(View container, String postType) {
        container.setOnClickListener(v -> {
            selectedPostType = postType;
            applyCombinedFilter();
        });
    }

    private void applyCombinedFilter() {
        for (Map.Entry<String, TextView> entry : typeChipMap.entrySet()) {
            boolean isSelected = entry.getKey().equals(selectedPostType);
            TextView tv = entry.getValue();
            tv.setSelected(isSelected);
            tv.setTextColor(isSelected ? Color.WHITE : Color.parseColor("#191F28"));
            tv.setTypeface(null, isSelected ? Typeface.BOLD : Typeface.NORMAL);
        }

        List<CommunityPost> filtered = new ArrayList<>();
        for (CommunityPost post : CommunityRepository.getAllPosts()) {
            boolean matchCategory = (selectedServiceCategory == null)
                    || post.getServiceCategory().equals(selectedServiceCategory);
            boolean matchType = "전체".equals(selectedPostType)
                    || post.getPostType().equals(selectedPostType);

            if (matchCategory && matchType) {
                filtered.add(post);
            }
        }

        adapter.submitList(filtered);
        tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }
}