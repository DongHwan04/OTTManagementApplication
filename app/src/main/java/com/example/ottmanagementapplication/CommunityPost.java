package com.example.ottmanagementapplication;

import androidx.annotation.DrawableRes;

import java.util.ArrayList;
import java.util.List;

public class CommunityPost {
    private final String id;
    private final String serviceCategory; // "영상", "음악", "배달"
    private final String postType;        // "추천", "후기", "팁"
    private final String serviceName;
    @DrawableRes
    private final int serviceIconResId;
    private final String content;
    private final String userTag;

    // 상세 화면용 추가 필드 (기존 생성자 호출 시 더미 데이터로 자동 초기화)
    private final String title;
    private final String timestamp;
    private final int viewCount;
    private int likeCount;
    private int dislikeCount;
    private final List<CommunityComment> comments;

    public CommunityPost(String id, String serviceCategory, String postType,
                         String serviceName, @DrawableRes int serviceIconResId,
                         String content, String userTag) {
        this.id = id;
        this.serviceCategory = serviceCategory;
        this.postType = postType;
        this.serviceName = serviceName;
        this.serviceIconResId = serviceIconResId;
        this.content = content;
        this.userTag = userTag;

        // TODO: [백엔드/프론트엔드 담당자 영역] 실제 게시글 상세 API/DB 필드 연동
        // 여기도 더미 데이터입니다. 실제 구현 시 해당 작업도 필요합니다.
        this.title = "제목";
        this.timestamp = "15분 전";
        this.viewCount = 128;
        this.likeCount = 24;
        this.dislikeCount = 1;
        this.comments = createDummyComments(userTag);
    }

    private List<CommunityComment> createDummyComments(String authorTag) {
        List<CommunityComment> dummyList = new ArrayList<>();
        dummyList.add(new CommunityComment(
                1L, "#1084", "10분 전",
                "댓글",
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

    // 상세 화면용 추가 Getter
    public String getTitle() { return title; }
    public String getTimestamp() { return timestamp; }
    public int getViewCount() { return viewCount; }
    public int getLikeCount() { return likeCount; }
    public int getDislikeCount() { return dislikeCount; }
    public List<CommunityComment> getComments() { return comments; }
    public int getCommentCount() { return comments != null ? comments.size() : 0; }
}