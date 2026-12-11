package com.example.ottmanagementapplication;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.ViewCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class CommunityDetailFragment extends Fragment {

    public static final String ARG_POST_ID = "arg_post_id";
    public static final String ARG_SERVICE_NAME = "arg_service_name";
    public static final String ARG_SERVICE_CATEGORY = "arg_service_category";
    public static final String ARG_POST_TYPE = "arg_post_type";
    public static final String ARG_USER_TAG = "arg_user_tag";
    public static final String ARG_TITLE = "arg_title";
    public static final String ARG_CONTENT = "arg_content";
    public static final String ARG_LIKE_COUNT = "arg_like_count";
    public static final String ARG_DISLIKE_COUNT = "arg_dislike_count";

    private static final int REACTION_NONE = 0;
    private static final int REACTION_LIKE = 1;
    private static final int REACTION_DISLIKE = -1;

    private int reactionState = REACTION_NONE;
    private int likeCount = 24;
    private int dislikeCount = 1;
    private String postAuthorTag = "User #0421";

    @Nullable
    private CommunityPost targetPost;

    private LinearLayout llLikeChip;
    private ImageView ivLikeIcon;
    private TextView tvLikeLabel;
    private TextView tvLikeCount;

    private LinearLayout llDislikeChip;
    private ImageView ivDislikeIcon;
    private TextView tvDislikeLabel;
    private TextView tvDislikeCount;

    private TextView tvPostCommentCount;
    private TextView tvCommentSectionTitle;
    private EditText etCommentInput;
    private NestedScrollView nestedScrollView;

    private List<CommunityComment> commentList = new ArrayList<>();
    private CommunityCommentAdapter commentAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_community_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageButton ibBack = view.findViewById(R.id.ib_community_detail_back);
        ImageButton ibMore = view.findViewById(R.id.ib_community_detail_more);
        nestedScrollView = view.findViewById(R.id.nsv_community_detail);

        ImageView ivServiceIcon = view.findViewById(R.id.iv_detail_post_service_icon);
        TextView tvServiceName = view.findViewById(R.id.tv_detail_post_service_name);
        TextView tvServiceCategory = view.findViewById(R.id.tv_detail_service_category);
        TextView tvPostTypeBadge = view.findViewById(R.id.tv_detail_post_type_badge);
        TextView tvPostMeta = view.findViewById(R.id.tv_detail_post_meta);
        TextView tvPostTitle = view.findViewById(R.id.tv_detail_post_title);
        TextView tvPostContent = view.findViewById(R.id.tv_detail_post_content);

        FrameLayout btnLike = view.findViewById(R.id.btn_post_like);
        llLikeChip = view.findViewById(R.id.ll_post_like_chip);
        ivLikeIcon = view.findViewById(R.id.iv_post_like_icon);
        tvLikeLabel = view.findViewById(R.id.tv_post_like_label);
        tvLikeCount = view.findViewById(R.id.tv_post_like_count);

        FrameLayout btnDislike = view.findViewById(R.id.btn_post_dislike);
        llDislikeChip = view.findViewById(R.id.ll_post_dislike_chip);
        ivDislikeIcon = view.findViewById(R.id.iv_post_dislike_icon);
        tvDislikeLabel = view.findViewById(R.id.tv_post_dislike_label);
        tvDislikeCount = view.findViewById(R.id.tv_post_dislike_count);

        tvPostCommentCount = view.findViewById(R.id.tv_post_comment_count);
        tvCommentSectionTitle = view.findViewById(R.id.tv_comment_section_title);
        RecyclerView rvComments = view.findViewById(R.id.rv_community_comments);
        etCommentInput = view.findViewById(R.id.et_community_comment_input);
        MaterialCardView btnSendComment = view.findViewById(R.id.btn_community_comment_send);

        Bundle args = getArguments();
        String postId = args != null ? args.getString(ARG_POST_ID) : null;
        targetPost = CommunityRepository.getPostById(postId);

        String serviceName = args != null ? args.getString(ARG_SERVICE_NAME, "서비스") : "서비스";
        String serviceCategory = args != null ? args.getString(ARG_SERVICE_CATEGORY, "카테고리") : "카테고리";
        String postType = args != null ? args.getString(ARG_POST_TYPE, "추천") : "추천";
        postAuthorTag = args != null ? args.getString(ARG_USER_TAG, "User #0421") : "User #0421";
        String title = args != null ? args.getString(ARG_TITLE, "제목") : "제목";
        String content = args != null ? args.getString(ARG_CONTENT, "") : "";
        int iconResId = args != null
                ? args.getInt("arg_service_icon_res_id", R.drawable.ic_youtube)
                : R.drawable.ic_youtube;

        if (targetPost != null) {
            likeCount = targetPost.getLikeCount();
            dislikeCount = targetPost.getDislikeCount();
            reactionState = targetPost.getReactionState();
            commentList = targetPost.getComments();
        } else {
            likeCount = args != null ? args.getInt(ARG_LIKE_COUNT, 24) : 24;
            dislikeCount = args != null ? args.getInt(ARG_DISLIKE_COUNT, 1) : 1;
            commentList = new ArrayList<>();
        }

        ivServiceIcon.setImageResource(iconResId);
        tvServiceName.setText(serviceName);
        tvServiceCategory.setText(serviceCategory);
        tvPostTypeBadge.setText(postType);
        tvPostMeta.setText(postAuthorTag + " · "
                + (targetPost != null ? targetPost.getTimestamp() : "15분 전")
                + " · 조회 " + (targetPost != null ? targetPost.getViewCount() : 128));
        tvPostTitle.setText(title);
        tvPostContent.setText(content);

        ibBack.setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());
        ibMore.setOnClickListener(v -> showPostOptionsDialog());

        updateReactionUi();
        btnLike.setOnClickListener(v -> onReactionClicked(REACTION_LIKE));
        btnDislike.setOnClickListener(v -> onReactionClicked(REACTION_DISLIKE));

        commentAdapter = new CommunityCommentAdapter();
        rvComments.setAdapter(commentAdapter);
        commentAdapter.submitList(commentList);
        updateCommentCountUi();

        btnSendComment.setOnClickListener(v -> submitNewComment());
        etCommentInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                submitNewComment();
                return true;
            }
            return false;
        });
    }

    private void onReactionClicked(int targetReaction) {
        if (reactionState == targetReaction) {
            if (targetReaction == REACTION_LIKE) likeCount--;
            else dislikeCount--;
            reactionState = REACTION_NONE;
        } else {
            if (reactionState == REACTION_LIKE) likeCount--;
            else if (reactionState == REACTION_DISLIKE) dislikeCount--;

            if (targetReaction == REACTION_LIKE) likeCount++;
            else dislikeCount++;
            reactionState = targetReaction;
        }

        if (targetPost != null) {
            targetPost.setLikeCount(likeCount);
            targetPost.setDislikeCount(dislikeCount);
            targetPost.setReactionState(reactionState);
        }
        updateReactionUi();
    }

    private void updateReactionUi() {
        tvLikeCount.setText(String.valueOf(likeCount));
        tvDislikeCount.setText(String.valueOf(dislikeCount));

        boolean isLiked = (reactionState == REACTION_LIKE);
        boolean isDisliked = (reactionState == REACTION_DISLIKE);

        ViewCompat.setBackgroundTintList(llLikeChip, ColorStateList.valueOf(
                Color.parseColor(isLiked ? "#1E3A34" : "#333333")
        ));
        int likeColor = Color.parseColor(isLiked ? "#4DD0B1" : "#E5E8EB");
        ImageViewCompat.setImageTintList(ivLikeIcon, ColorStateList.valueOf(likeColor));
        tvLikeLabel.setTextColor(likeColor);
        tvLikeCount.setTextColor(isLiked ? likeColor : Color.WHITE);

        ViewCompat.setBackgroundTintList(llDislikeChip, ColorStateList.valueOf(
                Color.parseColor(isDisliked ? "#3D2426" : "#333333")
        ));
        int dislikeColor = Color.parseColor(isDisliked ? "#FF5A5F" : "#E5E8EB");
        ImageViewCompat.setImageTintList(ivDislikeIcon, ColorStateList.valueOf(dislikeColor));
        tvDislikeLabel.setTextColor(dislikeColor);
        tvDislikeCount.setTextColor(isDisliked ? dislikeColor : Color.WHITE);
    }

    private void submitNewComment() {
        String text = etCommentInput.getText().toString().trim();
        if (TextUtils.isEmpty(text)) {
            Toast.makeText(requireContext(), "댓글 내용을 입력해주세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        CommunityComment newComment = new CommunityComment(
                System.currentTimeMillis(),
                "User #0000",
                "방금 전",
                text,
                false,
                0,
                false
        );

        commentList.add(newComment);
        commentAdapter.addComment(newComment);
        updateCommentCountUi();

        etCommentInput.setText("");
        hideKeyboard();

        nestedScrollView.post(() -> nestedScrollView.fullScroll(View.FOCUS_DOWN));
    }

    private void updateCommentCountUi() {
        int count = commentList.size();
        tvPostCommentCount.setText(String.valueOf(count));
        tvCommentSectionTitle.setText("댓글 " + count + "개");
    }

    private void showPostOptionsDialog() {
        final String[] options = {"게시글 신고하기", "게시글 공유하기"};
        new AlertDialog.Builder(requireContext())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        Toast.makeText(requireContext(), "신고가 접수되었습니다.", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(requireContext(), "게시글 링크가 복사되었습니다.", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void hideKeyboard() {
        View focus = requireActivity().getCurrentFocus();
        if (focus != null) {
            InputMethodManager imm = (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
            }
        }
    }
}