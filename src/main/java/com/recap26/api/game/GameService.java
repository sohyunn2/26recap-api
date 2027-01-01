package com.recap26.api.game;

import com.recap26.api.common.League;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GameService {

    private final GameRepository gameRepository;

    /** 한 해 경기를 날짜별로 묶어서: { "2026-01-10": [ ... ], ... }  team이 있으면 그 팀 경기만 */
    public Map<String, List<GameDto>> gamesByDate(League league, int year, String team) {
        List<Game> games = gameRepository.findAllByLeagueAndPeriod(
                league, LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31));

        Map<String, List<GameDto>> result = new LinkedHashMap<>();
        for (Game g : games) {
            if (team != null && !team.isBlank()
                    && !g.getHomeTeam().getShortName().equals(team)
                    && !g.getAwayTeam().getShortName().equals(team)) continue;
            result.computeIfAbsent(g.getGameDate().toString(), d -> new ArrayList<>()).add(GameDto.from(g));
        }
        return result;
    }
}
