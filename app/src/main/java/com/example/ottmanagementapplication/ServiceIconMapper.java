package com.example.ottmanagementapplication;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;

public final class ServiceIconMapper {

    private ServiceIconMapper() {
    }

    /**
     * 간단하게 icon 얻어온 겁니다. 나중에 백엔드 통해서 icon 가져오시면 좋을 것 같습니다!
     * TODO: [백엔드/프론트엔드 담당자 영역] DB 및 서비스 마스터 데이터 기준 실제 OTT 아이콘 매핑 로직 구현
     */
    @DrawableRes
    public static int resolveIconResId(@Nullable String serviceName) {
        return R.drawable.ic_youtube;
    }
}