package com.example.ottmanagementapplication;

import androidx.annotation.DrawableRes;

import java.util.ArrayList;
import java.util.List;

public class CommunityPost {
    private final String id;
    private final String serviceCategory; // "영상", "음악"
    private final String postType;        // "추천", "후기", "팁"
    private final String serviceName;
    @DrawableRes
    private final int serviceIconResId;
    private final String content;
    private final String userTag;

    // 상세 화면용 추가 필드
    private final String title;
    private final String timestamp;
    private final int viewCount;
    private int likeCount;
    private int dislikeCount;
    private int reactionState; // 0: 없음, 1: 좋아요, -1: 싫어요
    private final List<CommunityComment> comments;

    // 기존 7개 파라미터 생성자 (더미 데이터용)
    public CommunityPost(String id, String serviceCategory, String postType,
                         String serviceName, @DrawableRes int serviceIconResId,
                         String content, String userTag) {
        this.id = id;
        this.serviceCategory = serviceCategory;
        this.postType = postType;
        this.serviceName = serviceName;
        this.serviceIconResId = serviceIconResId;
        this.title = serviceName;
        this.content = content;
        this.userTag = userTag;

        this.timestamp = "15분 전";
        this.viewCount = 128;
        this.likeCount = 24;
        this.dislikeCount = 1;
        this.reactionState = 0;
        this.comments = createDummyComments(userTag);
    }

    // 게시글 작성 화면에서 직접 입력한 제목(title)을 받는 오버로딩 생성자
    public CommunityPost(String id, String serviceCategory, String postType,
                         String serviceName, @DrawableRes int serviceIconResId,
                         String title, String content, String userTag) {
        this.id = id;
        this.serviceCategory = serviceCategory;
        this.postType = postType;
        this.serviceName = serviceName;
        this.serviceIconResId = serviceIconResId;
        this.title = title;
        this.content = content;
        this.userTag = userTag;

        this.timestamp = "방금 전";
        this.viewCount = 1;
        this.likeCount = 0;
        this.dislikeCount = 0;
        this.reactionState = 0;
        this.comments = new ArrayList<>();
    }

    private List<CommunityComment> createDummyComments(String authorTag) {
        List<CommunityComment> dummyList = new ArrayList<>();
        dummyList.add(new CommunityComment(
                1L, "User #1084", "10분 전",
                "오",
                false, 4, false
        ));
        return dummyList;
    }

    public String getId() { return id; }
    public String getServiceCategory() { return serviceCategory; }
    public String getPostType() { return postType; }
    public String getServiceName() { return serviceName; }
    public int getServiceIconResId() { return serviceIconResId; }
    public String getContent() { return content; }
    public String getUserTag() { return userTag; }

    public String getTitle() { return title; }
    public String getTimestamp() { return timestamp; }
    public int getViewCount() { return viewCount; }

    public int getLikeCount() { return likeCount; }
    public void setLikeCount(int likeCount) { this.likeCount = likeCount; }

    public int getDislikeCount() { return dislikeCount; }
    public void setDislikeCount(int dislikeCount) { this.dislikeCount = dislikeCount; }

    public int getReactionState() { return reactionState; }
    public void setReactionState(int reactionState) { this.reactionState = reactionState; }

    public List<CommunityComment> getComments() { return comments; }
    public int getCommentCount() { return comments != null ? comments.size() : 0; }
}