package com.example.ottmanagementapplication;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

public class MovieDetailUiModel {
    private final int contentId;
    private final String title;
    private final String platformName;
    @DrawableRes
    private final int imageResId;
    private final String genre;
    private final int releaseYear;
    private final float popularity;
    private final String description;

    // 서버에서 추후 내려올 확장 정보용 Key-Value 맵 (예: "러닝타임" -> "169분", "관람등급" -> "12세 이상")
    private final Map<String, String> extraSpecs;
    // 서버에서 추후 내려올 OTT 바로가기 링크 (null이면 'OTT에서 보기' 버튼 자동 숨김)
    @Nullable
    private final String deepLinkUrl;

    public MovieDetailUiModel(int contentId,
                              String title,
                              String platformName,
                              @DrawableRes int imageResId,
                              String genre,
                              int releaseYear,
                              float popularity,
                              String description,
                              @Nullable Map<String, String> extraSpecs,
                              @Nullable String deepLinkUrl) {
        this.contentId = contentId;
        this.title = title;
        this.platformName = platformName;
        this.imageResId = imageResId;
        this.genre = genre;
        this.releaseYear = releaseYear;
        this.popularity = popularity;
        this.description = description;
        this.extraSpecs = extraSpecs != null ? extraSpecs : new LinkedHashMap<>();
        this.deepLinkUrl = deepLinkUrl;
    }

    public int getContentId() { return contentId; }
    public String getTitle() { return title; }
    public String getPlatformName() { return platformName; }
    public int getImageResId() { return imageResId; }
    public String getGenre() { return genre; }
    public int getReleaseYear() { return releaseYear; }
    public float getPopularity() { return popularity; }
    public String getDescription() { return description; }
    @NonNull
    public Map<String, String> getExtraSpecs() { return extraSpecs; }
    @Nullable
    public String getDeepLinkUrl() { return deepLinkUrl; }
}