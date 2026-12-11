package com.example.ottmanagementapplication;

import androidx.annotation.NonNull;

import java.util.LinkedHashMap;
import java.util.Map;

public final class MovieDetailRepository {

    public interface DetailCallback {
        void onSuccess(@NonNull MovieDetailUiModel detail);
        void onError(@NonNull String message);
    }

    private MovieDetailRepository() {
    }

    /**
     * 콘텐츠 상세 정보 조회 (현재: 기본 Movie 데이터 + 샘플 메타데이터 반환)
     * TODO: [서버 연동 시 교체 지점] Retrofit / DB 비동기 조회 후 서버 응답 필드를 extraSpecs에 매핑
     */
    public static void fetchMovieDetail(@NonNull Movie baseMovie, @NonNull DetailCallback callback) {
        Map<String, String> sampleSpecs = new LinkedHashMap<>();
        sampleSpecs.put("제공 플랫폼", MovieList.getPlatformName(baseMovie.getPlatformId()));
        sampleSpecs.put("장르 / 개봉", baseMovie.getGenre() + " · " + baseMovie.getReleaseYear() + "년");
        sampleSpecs.put("상세 정보", "서버 상세 데이터 연동 예정");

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
                null // 추후 서버에서 OTT 딥링크 URL 전달 시 문자열 대입
        );

        callback.onSuccess(uiModel);
    }
}