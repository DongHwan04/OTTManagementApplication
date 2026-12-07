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

        // 아래 플랫폼 배정은 앱 시연을 위한 가상 데이터이며 실제 제공 여부를 의미하지 않음
        // Netflix (8)
        movies.add(new Movie(1, "인터스텔라", PLATFORM_NETFLIX, "SF",
                "인류의 생존을 위해 새로운 행성을 찾아 우주로 떠나는 탐험 이야기.",
                4.8f, R.drawable.ic_netflix, 2014));
        movies.add(new Movie(4, "테넷", PLATFORM_NETFLIX, "SF",
                "시간의 흐름을 뒤집는 기술을 둘러싼 첩보 액션 영화.",
                4.1f, R.drawable.ic_netflix, 2020));
        movies.add(new Movie(8, "매트릭스", PLATFORM_NETFLIX, "SF",
                "현실이라고 믿었던 세계의 진실을 마주한 한 남자의 이야기.",
                4.8f, R.drawable.ic_netflix, 1999));
        movies.add(new Movie(10, "기생충", PLATFORM_NETFLIX, "스릴러",
                "전혀 다른 두 가족의 만남으로 시작되는 예측할 수 없는 사건.",
                4.9f, R.drawable.ic_netflix, 2019));
        movies.add(new Movie(11, "라라랜드", PLATFORM_NETFLIX, "로맨스",
                "꿈을 좇는 재즈 피아니스트와 배우 지망생의 사랑과 선택.",
                4.5f, R.drawable.ic_netflix, 2016));
        movies.add(new Movie(12, "극한직업", PLATFORM_NETFLIX, "코미디",
                "잠복 수사를 위해 치킨집을 운영하게 된 형사들의 이야기.",
                4.3f, R.drawable.ic_netflix, 2019));
        movies.add(new Movie(13, "위플래쉬", PLATFORM_NETFLIX, "드라마",
                "최고의 연주자가 되려는 학생과 완벽주의 지휘자의 갈등.",
                4.7f, R.drawable.ic_netflix, 2014));
        movies.add(new Movie(14, "부산행", PLATFORM_NETFLIX, "액션",
                "좀비 사태 속에서 열차에 오른 사람들이 생존을 위해 사투를 벌인다.",
                4.4f, R.drawable.ic_netflix, 2016));

        // Disney+ (8)
        movies.add(new Movie(2, "어벤져스", PLATFORM_DISNEY_PLUS, "액션",
                "각자의 능력을 가진 영웅들이 힘을 합쳐 지구를 위협하는 적에 맞선다.",
                4.7f, R.drawable.ic_disneyplus, 2012));
        movies.add(new Movie(5, "스타워즈: 제국의 역습", PLATFORM_DISNEY_PLUS, "SF",
                "은하계의 운명을 건 반란군과 제국의 대결.",
                4.9f, R.drawable.ic_disneyplus, 1980));
        movies.add(new Movie(15, "코코", PLATFORM_DISNEY_PLUS, "애니메이션",
                "음악을 사랑하는 소년이 가족의 비밀을 찾아 특별한 세계로 떠난다.",
                4.8f, R.drawable.ic_disneyplus, 2017));
        movies.add(new Movie(16, "인사이드 아웃", PLATFORM_DISNEY_PLUS, "애니메이션",
                "한 소녀의 마음속 감정들이 새로운 환경에 적응하며 벌어지는 이야기.",
                4.7f, R.drawable.ic_disneyplus, 2015));
        movies.add(new Movie(17, "가디언즈 오브 갤럭시", PLATFORM_DISNEY_PLUS, "SF",
                "개성 강한 우주 모험가들이 힘을 합쳐 은하계의 위기에 맞선다.",
                4.5f, R.drawable.ic_disneyplus, 2014));
        movies.add(new Movie(18, "알라딘", PLATFORM_DISNEY_PLUS, "판타지",
                "마법의 램프를 발견한 청년이 새로운 운명과 모험을 마주한다.",
                4.4f, R.drawable.ic_disneyplus, 2019));
        movies.add(new Movie(19, "프리 가이", PLATFORM_DISNEY_PLUS, "코미디",
                "게임 속 배경 인물이 자신의 세계가 게임이라는 사실을 깨닫는다.",
                4.1f, R.drawable.ic_disneyplus, 2021));
        movies.add(new Movie(20, "타이타닉", PLATFORM_DISNEY_PLUS, "로맨스",
                "거대한 여객선에서 만난 두 사람의 사랑과 비극을 그린 작품.",
                4.6f, R.drawable.ic_disneyplus, 1997));

        // Coupang Play (7)
        movies.add(new Movie(6, "스파이더맨", PLATFORM_COUPANG_PLAY, "액션",
                "평범한 학생이 특별한 능력을 얻고 영웅으로 성장하는 이야기.",
                4.3f, R.drawable.ic_coupangplay, 2002));
        movies.add(new Movie(9, "다크 나이트", PLATFORM_COUPANG_PLAY, "액션",
                "고담시를 지키려는 배트맨과 혼돈을 퍼뜨리는 조커의 대결.",
                4.9f, R.drawable.ic_coupangplay, 2008));
        movies.add(new Movie(21, "서울의 봄", PLATFORM_COUPANG_PLAY, "드라마",
                "격변의 시대에 권력을 둘러싸고 벌어지는 긴박한 사건.",
                4.6f, R.drawable.ic_coupangplay, 2023));
        movies.add(new Movie(22, "범죄도시", PLATFORM_COUPANG_PLAY, "액션",
                "강력계 형사가 새로운 범죄 조직에 맞서 수사를 펼친다.",
                4.2f, R.drawable.ic_coupangplay, 2017));
        movies.add(new Movie(23, "건축학개론", PLATFORM_COUPANG_PLAY, "로맨스",
                "오래전 첫사랑과 재회한 두 사람이 과거의 기억을 되짚는다.",
                4.0f, R.drawable.ic_coupangplay, 2012));
        movies.add(new Movie(24, "완벽한 타인", PLATFORM_COUPANG_PLAY, "코미디",
                "저녁 식사 중 휴대전화를 공개하는 게임이 예상치 못한 비밀을 드러낸다.",
                4.1f, R.drawable.ic_coupangplay, 2018));
        movies.add(new Movie(25, "곡성", PLATFORM_COUPANG_PLAY, "공포",
                "한 마을에서 벌어진 의문의 사건을 조사하는 경찰의 이야기.",
                4.3f, R.drawable.ic_coupangplay, 2016));

        // WATCHA (7)
        movies.add(new Movie(3, "컨저링", PLATFORM_WATCHA, "공포",
                "초자연적인 현상을 조사하는 부부에게 벌어지는 공포 이야기.",
                4.2f, R.drawable.ic_watcha, 2013));
        movies.add(new Movie(7, "애나벨", PLATFORM_WATCHA, "공포",
                "정체를 알 수 없는 존재가 깃든 인형을 둘러싼 공포.",
                3.9f, R.drawable.ic_watcha, 2014));
        movies.add(new Movie(26, "그랜드 부다페스트 호텔", PLATFORM_WATCHA, "코미디",
                "유럽의 한 호텔에서 벌어지는 기상천외한 모험과 소동.",
                4.5f, R.drawable.ic_watcha, 2014));
        movies.add(new Movie(27, "문라이트", PLATFORM_WATCHA, "드라마",
                "한 인물이 성장 과정에서 겪는 정체성과 관계의 변화를 그린다.",
                4.4f, R.drawable.ic_watcha, 2016));
        movies.add(new Movie(28, "헤어질 결심", PLATFORM_WATCHA, "로맨스",
                "한 형사가 의문의 사건을 수사하며 용의자에게 복잡한 감정을 느낀다.",
                4.6f, R.drawable.ic_watcha, 2022));
        movies.add(new Movie(29, "셔터 아일랜드", PLATFORM_WATCHA, "스릴러",
                "외딴 섬의 병원에서 실종 사건을 조사하던 수사관이 혼란에 빠진다.",
                4.5f, R.drawable.ic_watcha, 2010));
        movies.add(new Movie(30, "센과 치히로의 행방불명", PLATFORM_WATCHA, "애니메이션",
                "낯선 세계에 들어간 소녀가 가족을 구하기 위해 성장해 나간다.",
                4.8f, R.drawable.ic_watcha, 2001));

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
