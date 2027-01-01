package com.recap26.api.team;

import com.recap26.api.common.League;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 팀. 같은 리그 안에서 짧은 이름(shortName)은 하나만 */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"league", "shortName"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private League league;

    /** 일정 페이지에 나오는 이름 (예: 우리은행) */
    @Column(nullable = false, length = 30)
    private String shortName;

    /** 정식 이름 (예: 아산 우리은행 우리WON) */
    @Column(length = 60)
    private String fullName;

    public Team(League league, String shortName, String fullName) {
        this.league = league;
        this.shortName = shortName;
        this.fullName = fullName;
    }
}
