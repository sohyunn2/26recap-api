package com.recap26.api.game;

import com.recap26.api.common.League;
import com.recap26.api.team.Team;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

/** 끝난 경기 하나 */
@Entity
@Table(indexes = {
        @Index(name = "idx_game_league_date", columnList = "league, gameDate")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Game {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private League league;

    @Column(nullable = false)
    private LocalDate gameDate;

    private LocalTime startTime;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Team homeTeam;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Team awayTeam;

    private int homeScore;
    private int awayScore;

    @Column(length = 60)
    private String stadium;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Series series;

    /** 슈퍼컵, PO, 챔프전 같은 표시 */
    @Column(length = 20)
    private String note;

    /** 원본 사이트 기준 경기 식별값 (예: wkbl-046-01-60). 같은 경기 두 번 저장 방지 */
    @Column(nullable = false, unique = true, length = 60)
    private String sourceKey;

    @Builder
    public Game(League league, LocalDate gameDate, LocalTime startTime, Team homeTeam, Team awayTeam,
                int homeScore, int awayScore, String stadium, Series series, String note, String sourceKey) {
        this.league = league;
        this.gameDate = gameDate;
        this.startTime = startTime;
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.homeScore = homeScore;
        this.awayScore = awayScore;
        this.stadium = stadium;
        this.series = series;
        this.note = note;
        this.sourceKey = sourceKey;
    }
}
