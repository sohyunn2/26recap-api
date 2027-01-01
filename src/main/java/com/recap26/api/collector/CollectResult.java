package com.recap26.api.collector;

/** 수집 결과: 읽은 경기 수, 새로 저장한 수, 이미 있어서 건너뛴 수 */
public record CollectResult(String league, int found, int saved, int skipped) {

    public CollectResult plus(CollectResult o) {
        return new CollectResult(league, found + o.found, saved + o.saved, skipped + o.skipped);
    }
}
