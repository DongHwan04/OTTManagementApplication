package com.example.ottmanagementapplication;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class CommunityRepository {

    private static final List<CommunityPost> POSTS = new ArrayList<>();
    private static boolean isInitialized = false;

    private CommunityRepository() {
    }

    private static void ensureInitialized() {
        if (isInitialized) return;
        POSTS.clear();
        POSTS.add(new CommunityPost(
                "1", "영상", "추천", "유튜브 프리미엄",
                R.drawable.ic_youtube, "내용.", "#1024"
        ));
        isInitialized = true;
    }

    @NonNull
    public static List<CommunityPost> getAllPosts() {
        ensureInitialized();
        return new ArrayList<>(POSTS);
    }

    public static void addPost(@NonNull CommunityPost post) {
        ensureInitialized();
        POSTS.add(0, post);
    }

    @Nullable
    public static CommunityPost getPostById(@Nullable String postId) {
        if (postId == null) return null;
        ensureInitialized();
        for (CommunityPost post : POSTS) {
            if (postId.equals(post.getId())) {
                return post;
            }
        }
        return null;
    }
}