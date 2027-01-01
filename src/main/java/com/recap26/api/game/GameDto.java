package com.recap26.api.game;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * 사이트(data/*.json)와 같은 모양으로 응답:
 * { "away": "하나은행", "home": "삼성생명", "as": 75, "hs": 57, "stadium": "...", "series": "regular" }
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record GameDto(String away, String home, int as, int hs, String stadium, String series, String note) {

    public static GameDto from(Game g) {
        return new GameDto(
                g.getAwayTeam().getShortName(),
                g.getHomeTeam().getShortName(),
                g.getAwayScore(),
                g.getHomeScore(),
                g.getStadium(),
                g.getSeries().name().toLowerCase(),
                g.getNote());
    }
}
