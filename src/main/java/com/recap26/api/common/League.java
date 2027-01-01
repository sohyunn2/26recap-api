package com.recap26.api.common;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 리그 종류. code는 사이트(script.js LEAGUES의 id)와 맞춤 */
@Getter
@RequiredArgsConstructor
public enum League {
    KBO("kbo", "KBO"),
    KBL("kbl", "KBL"),
    WKBL("wkbl", "WKBL"),
    VM("vm", "V-리그 남자부"),
    VW("vw", "V-리그 여자부"),
    K1("k1", "K리그1");

    private final String code;
    private final String label;

    public static League fromCode(String code) {
        for (League l : values()) {
            if (l.code.equalsIgnoreCase(code)) return l;
        }
        throw new IllegalArgumentException("알 수 없는 리그: " + code);
    }
}
