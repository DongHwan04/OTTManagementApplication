package com.example.ottmanagementapplication;

public class CommunityComment {
    private final long id;
    private final String userTag;
    private final String timestamp;
    private final String content;
    private final boolean isPostAuthor;
    private int likeCount;
    private boolean isLiked;

    public CommunityComment(long id, String userTag, String timestamp, String content,
                            boolean isPostAuthor, int likeCount, boolean isLiked) {
        this.id = id;
        this.userTag = userTag;
        this.timestamp = timestamp;
        this.content = content;
        this.isPostAuthor = isPostAuthor;
        this.likeCount = likeCount;
        this.isLiked = isLiked;
    }

    public long getId() { return id; }
    public String getUserTag() { return userTag; }
    public String getTimestamp() { return timestamp; }
    public String getContent() { return content; }
    public boolean isPostAuthor() { return isPostAuthor; }
    public int getLikeCount() { return likeCount; }
    public boolean isLiked() { return isLiked; }

    public void toggleLike() {
        isLiked = !isLiked;
        likeCount += isLiked ? 1 : -1;
    }
}