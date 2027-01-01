package com.recap26.api.team;

import com.recap26.api.common.League;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeamRepository extends JpaRepository<Team, Long> {
    Optional<Team> findByLeagueAndShortName(League league, String shortName);
    List<Team> findByLeagueOrderByShortNameAsc(League league);
}
