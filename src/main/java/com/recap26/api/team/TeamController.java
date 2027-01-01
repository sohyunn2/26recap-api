package com.recap26.api.team;

import com.recap26.api.common.League;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leagues")
@RequiredArgsConstructor
public class TeamController {

    private final TeamRepository teamRepository;

    /** GET /api/leagues/wkbl/teams → [{ "name": "KB스타즈", "fullName": "청주 KB스타즈" }, ...] */
    @GetMapping("/{league}/teams")
    public List<TeamDto> teams(@PathVariable String league) {
        return teamRepository.findByLeagueOrderByShortNameAsc(League.fromCode(league))
                .stream().map(TeamDto::from).toList();
    }
}
