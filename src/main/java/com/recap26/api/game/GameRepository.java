package com.recap26.api.game;

import com.recap26.api.common.League;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface GameRepository extends JpaRepository<Game, Long> {

    boolean existsBySourceKey(String sourceKey);

    /** 리그·기간으로 조회. 팀까지 한 번에 가져옴 (fetch join → 경기마다 팀 쿼리가 또 나가는 N+1 방지) */
    @Query("""
            select g from Game g
            join fetch g.homeTeam join fetch g.awayTeam
            where g.league = :league and g.gameDate between :from and :to
            order by g.gameDate, g.startTime
            """)
    List<Game> findAllByLeagueAndPeriod(@Param("league") League league,
                                        @Param("from") LocalDate from,
                                        @Param("to") LocalDate to);
}
