package com.recap26.api.team;

import com.recap26.api.common.League;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/** 서버 켤 때 팀 목록을 넣어둠 (이미 있으면 건너뜀) */
@Component
@RequiredArgsConstructor
public class TeamInitializer implements CommandLineRunner {

    private final TeamRepository teamRepository;

    private static final Map<String, String> WKBL_TEAMS = Map.of(
            "KB스타즈", "청주 KB스타즈",
            "삼성생명", "용인 삼성생명 블루밍스",
            "신한은행", "인천 신한은행 에스버드",
            "우리은행", "아산 우리은행 우리WON",
            "하나은행", "부천 하나은행",
            "BNK 썸", "부산 BNK 썸"
    );

    @Override
    @Transactional
    public void run(String... args) {
        WKBL_TEAMS.forEach((shortName, fullName) ->
                teamRepository.findByLeagueAndShortName(League.WKBL, shortName)
                        .orElseGet(() -> teamRepository.save(new Team(League.WKBL, shortName, fullName))));
    }
}
