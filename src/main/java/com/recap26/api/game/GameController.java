package com.recap26.api.game;

import com.recap26.api.common.League;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class GameController {

    private final GameService gameService;

    /**
     * GET /api/games?league=wkbl                 → 2026년 WKBL 전체 (날짜별)
     * GET /api/games?league=wkbl&team=우리은행     → 그 팀 경기만
     * GET /api/games?league=wkbl&year=2027       → 다른 해
     */
    @GetMapping("/games")
    public Map<String, List<GameDto>> games(@RequestParam String league,
                                            @RequestParam(defaultValue = "2026") int year,
                                            @RequestParam(required = false) String team) {
        return gameService.gamesByDate(League.fromCode(league), year, team);
    }
}
