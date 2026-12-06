package com.example.ottmanagementapplication;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// 앱에서 사용하는 가상 영화 콘텐츠 데이터와 조회 기능을 관리
public class MovieList {

    // 플랫폼 ID는 앱 내부에서 사용하는 가상 데이터 식별자
    public static final int PLATFORM_NETFLIX = 1;
    public static final int PLATFORM_DISNEY_PLUS = 2;
    public static final int PLATFORM_COUPANG_PLAY = 3;
    public static final int PLATFORM_WATCHA = 4;

    // 더미 콘텐츠 목록은 한 번만 생성하고 조회 메서드에서 복사본을 반환
    private static final List<Movie> MOVIES = createMovies();

    private static List<Movie> createMovies() {
        List<Movie> movies = new ArrayList<>();

        // 기능 테스트를 위한 가상 데이터
        movies.add(new Movie(1, "인터스텔라", PLATFORM_NETFLIX, "SF",
                "인류의 생존을 위해 새로운 행성을 찾아 우주로 떠나는 탐험 이야기.",
                4.8f, R.drawable.ic_netflix, 2014));
        movies.add(new Movie(2, "어벤져스", PLATFORM_DISNEY_PLUS, "액션",
                "각자의 능력을 가진 영웅들이 힘을 합쳐 지구를 위협하는 적에 맞선다.",
                4.7f, R.drawable.ic_disneyplus, 2012));
        movies.add(new Movie(3, "컨저링", PLATFORM_WATCHA, "공포",
                "초자연적인 현상을 조사하는 부부에게 벌어지는 공포 이야기.",
                4.2f, R.drawable.ic_watcha, 2013));
        movies.add(new Movie(4, "테넷", PLATFORM_NETFLIX, "SF",
                "시간의 흐름을 뒤집는 기술을 둘러싼 첩보 액션 영화.",
                4.1f, R.drawable.ic_netflix, 2020));
        movies.add(new Movie(5, "스타워즈: 제국의 역습", PLATFORM_DISNEY_PLUS, "SF",
                "은하계의 운명을 건 반란군과 제국의 대결.",
                4.9f, R.drawable.ic_disneyplus, 1980));
        movies.add(new Movie(6, "스파이더맨", PLATFORM_COUPANG_PLAY, "액션",
                "평범한 학생이 특별한 능력을 얻고 영웅으로 성장하는 이야기.",
                4.3f, R.drawable.ic_coupangplay, 2002));
        movies.add(new Movie(7, "애나벨", PLATFORM_WATCHA, "공포",
                "정체를 알 수 없는 존재가 깃든 인형을 둘러싼 공포.",
                3.9f, R.drawable.ic_watcha, 2014));
        movies.add(new Movie(8, "매트릭스", PLATFORM_NETFLIX, "SF",
                "현실이라고 믿었던 세계의 진실을 마주한 한 남자의 이야기.",
                4.8f, R.drawable.ic_netflix, 1999));
        movies.add(new Movie(9, "다크 나이트", PLATFORM_COUPANG_PLAY, "액션",
                "고담시를 지키려는 배트맨과 혼돈을 퍼뜨리는 조커의 대결.",
                4.9f, R.drawable.ic_coupangplay, 2008));

        return movies;
    }

    // 전체 영화 목록 조회
    public static List<Movie> getMovies() {
        return new ArrayList<>(MOVIES);
    }

    // 콘텐츠 ID로 영화 한 편 조회
    public static Movie getMovieById(int contentId) {
        for (Movie movie : MOVIES) {
            if (movie.getContentId() == contentId) {
                return movie;
            }
        }
        return null;
    }

    // 플랫폼 ID로 영화 목록 조회
    public static List<Movie> getMoviesByPlatform(int platformId) {
        List<Movie> result = new ArrayList<>();
        for (Movie movie : MOVIES) {
            if (movie.getPlatformId() == platformId) {
                result.add(movie);
            }
        }
        return result;
    }

    // 장르로 영화 목록 조회 (대소문자 구분 없이 비교)
    public static List<Movie> getMoviesByGenre(String genre) {
        List<Movie> result = new ArrayList<>();
        if (genre == null || genre.trim().isEmpty()) {
            return result;
        }

        for (Movie movie : MOVIES) {
            if (movie.getGenre() != null && movie.getGenre().equalsIgnoreCase(genre.trim())) {
                result.add(movie);
            }
        }
        return result;
    }

    // 제목에 검색어가 포함된 영화 조회
    public static List<Movie> searchMovies(String keyword) {
        List<Movie> result = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return result;
        }

        String searchKeyword = keyword.trim().toLowerCase(Locale.ROOT);
        for (Movie movie : MOVIES) {
            if (movie.getTitle() != null
                    && movie.getTitle().toLowerCase(Locale.ROOT).contains(searchKeyword)) {
                result.add(movie);
            }
        }
        return result;
    }

    // 플랫폼 ID에 해당하는 플랫폼 이름 반환
    public static String getPlatformName(int platformId) {
        switch (platformId) {
            case PLATFORM_NETFLIX:
                return "Netflix";
            case PLATFORM_DISNEY_PLUS:
                return "Disney+";
            case PLATFORM_COUPANG_PLAY:
                return "Coupang Play";
            case PLATFORM_WATCHA:
                return "WATCHA";
            default:
                return "알 수 없는 플랫폼";
        }
    }

    //topMovies리스트
    public static List<Movie> getTopMovies() {
        List<Movie> topMovies = new ArrayList<>();
        topMovies.add(new Movie(2, "어벤져스", PLATFORM_DISNEY_PLUS, "액션",
                "각자의 능력을 가진 영웅들이 힘을 합쳐 지구를 위협하는 적에 맞선다.",
                4.7f, R.drawable.ic_disneyplus, 2012));

        topMovies.add(new Movie(8, "매트릭스", PLATFORM_NETFLIX, "SF",
                "현실이라고 믿었던 세계의 진실을 마주한 한 남자의 이야기.",
                4.8f, R.drawable.ic_netflix, 1999));

        topMovies.add(new Movie(6, "스파이더맨", PLATFORM_COUPANG_PLAY, "액션",
                "평범한 학생이 특별한 능력을 얻고 영웅으로 성장하는 이야기.",
                4.3f, R.drawable.ic_coupangplay, 2002));

        return topMovies;
    }
}
