package com.example.ottmanagementapplication;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public final class MovieDetailRepository {

    public interface DetailCallback {
        void onSuccess(@NonNull MovieDetailUiModel detail);
        void onError(@NonNull String message);
    }

    private MovieDetailRepository() {
    }

    public static void fetchMovieDetail(@NonNull Movie baseMovie, @NonNull DetailCallback callback) {
        fetchMovieDetail(baseMovie, null, callback);
    }

    /**
     * 콘텐츠 상세 정보 조회 (기본 영화 평점과 사용자 저장 별점을 분리하여 매핑)
     * TODO: [서버 연동 시 교체 지점] Retrofit / DB 비동기 조회 후 서버 응답 필드를 extraSpecs에 매핑
     */
    public static void fetchMovieDetail(@NonNull Movie baseMovie,
                                        @Nullable Float userRating,
                                        @NonNull DetailCallback callback) {
        Map<String, String> sampleSpecs = new LinkedHashMap<>();
        sampleSpecs.put("제공 플랫폼", MovieList.getPlatformName(baseMovie.getPlatformId()));
        sampleSpecs.put("장르 / 개봉", baseMovie.getGenre() + " · " + baseMovie.getReleaseYear() + "년");
        sampleSpecs.put("기본 평점", String.format(Locale.KOREA, "★ %.1f", baseMovie.getPopularity()));

        if (userRating != null) {
            sampleSpecs.put("내 시청 별점", String.format(Locale.KOREA, "★ %.1f / 5.0", userRating));
        }

        MovieDetailUiModel uiModel = new MovieDetailUiModel(
                baseMovie.getContentId(),
                baseMovie.getTitle(),
                MovieList.getPlatformName(baseMovie.getPlatformId()),
                baseMovie.getImageResId(),
                baseMovie.getGenre(),
                baseMovie.getReleaseYear(),
                baseMovie.getPopularity(),
                baseMovie.getDescription(),
                sampleSpecs,
                null
        );

        callback.onSuccess(uiModel);
    }
}