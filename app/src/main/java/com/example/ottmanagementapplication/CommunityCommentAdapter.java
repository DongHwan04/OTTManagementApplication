package com.example.ottmanagementapplication;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.widget.ImageViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class CommunityCommentAdapter extends RecyclerView.Adapter<CommunityCommentAdapter.CommentViewHolder> {

    private final List<CommunityComment> comments = new ArrayList<>();

    public void submitList(List<CommunityComment> newComments) {
        comments.clear();
        if (newComments != null) {
            comments.addAll(newComments);
        }
        notifyDataSetChanged();
    }

    public void addComment(CommunityComment comment) {
        comments.add(comment);
        notifyItemInserted(comments.size() - 1);
    }

    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_community_comment, parent, false);
        return new CommentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CommentViewHolder holder, int position) {
        CommunityComment comment = comments.get(position);

        holder.tvUserTag.setText(comment.getUserTag());
        holder.tvTimestamp.setText(comment.getTimestamp());
        holder.tvContent.setText(comment.getContent());
        holder.tvAuthorBadge.setVisibility(comment.isPostAuthor() ? View.VISIBLE : View.GONE);

        bindLikeState(holder, comment);

        holder.btnLike.setOnClickListener(v -> {
            comment.toggleLike();
            bindLikeState(holder, comment);
        });
    }

    private void bindLikeState(CommentViewHolder holder, CommunityComment comment) {
        holder.tvLikeCount.setText(String.valueOf(comment.getLikeCount()));
        int tintColor = comment.isLiked()
                ? Color.parseColor("#4DD0B1")
                : Color.parseColor("#8B95A1");
        ImageViewCompat.setImageTintList(holder.ivLikeIcon, ColorStateList.valueOf(tintColor));
        holder.tvLikeCount.setTextColor(comment.isLiked()
                ? Color.parseColor("#4DD0B1")
                : Color.parseColor("#E5E8EB"));
    }

    @Override
    public int getItemCount() {
        return comments.size();
    }

    static class CommentViewHolder extends RecyclerView.ViewHolder {
        final TextView tvUserTag;
        final TextView tvAuthorBadge;
        final TextView tvTimestamp;
        final TextView tvContent;
        final FrameLayout btnLike;
        final ImageView ivLikeIcon;
        final TextView tvLikeCount;

        CommentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserTag = itemView.findViewById(R.id.tv_comment_user_tag);
            tvAuthorBadge = itemView.findViewById(R.id.tv_comment_author_badge);
            tvTimestamp = itemView.findViewById(R.id.tv_comment_timestamp);
            tvContent = itemView.findViewById(R.id.tv_comment_content);
            btnLike = itemView.findViewById(R.id.btn_comment_like);
            ivLikeIcon = itemView.findViewById(R.id.iv_comment_like_icon);
            tvLikeCount = itemView.findViewById(R.id.tv_comment_like_count);
        }
    }
}