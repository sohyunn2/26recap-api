package com.recap26.api.collector;

import com.recap26.api.common.League;
import com.recap26.api.game.Game;
import com.recap26.api.game.GameRepository;
import com.recap26.api.game.Series;
import com.recap26.api.team.Team;
import com.recap26.api.team.TeamRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.time.YearMonth;

/**
 * WKBL(여자프로농구) 월별 일정 목록 HTML에서 끝난 경기만 읽어 저장.
 * (tools/sports_build.py 의 WKBL 부분을 옮긴 것)
 *  - 목록은 홈팀이 앞에 나옴 (HTML의 away/home 클래스는 반대로 붙어 있음)
 *  - game_type 01 = 정규리그, 10 = 올스타(가상 팀이라 뺌), 그 외 = 포스트시즌
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WkblCollector {

    private static final String LIST_URL =
            "https://www.wkbl.or.kr/game/sch/inc_list_1_new.asp?season_gu=%s&ym=%s&viewType=2&gun=1";
    private static final String REFERER = "https://www.wkbl.or.kr/game/sch/schedule1.asp";
    private static final String USER_AGENT =
            "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0 Safari/537.36";

    private static final Pattern GAME_TYPE = Pattern.compile("game_type=(\\d+)");
    private static final Pattern GAME_NO = Pattern.compile("game_no=(\\d+)");
    private static final DateTimeFormatter YMD = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final TeamRepository teamRepository;
    private final GameRepository gameRepository;

    /**
     * 연월 → WKBL 시즌 코드
     * 예) 2026-03 → "046"(2025-26 시즌), 2026-11 → "047", 2027-01 → "047"
     */
    public static String seasonOf(YearMonth ym) {
        int startYear = ym.getMonthValue() >= 7 ? ym.getYear() : ym.getYear() - 1;
        return String.format("%03d", 47 + (startYear - 2026));
    }

    /** season: 046(2025-26), 047(2026-27) …  ym: 202611 같은 연월 */
    @Transactional
    public CollectResult collectMonth(String season, String ym) throws IOException {
        Document doc = Jsoup.connect(String.format(LIST_URL, season, ym))
                .userAgent(USER_AGENT)
                .referrer(REFERER)
                .timeout(30_000)
                .get();
        return parse(doc, season);
    }

    CollectResult parse(Document doc, String season) {
        int found = 0, saved = 0, skipped = 0;

        for (Element row : doc.select("tr[id~=^\\d{8}$]")) {
            Elements names = row.select(".team_name");
            Elements scores = row.select(".txt_score");
            if (names.size() < 2 || scores.size() < 2) continue;          // 아직 안 한 경기
            if (scores.get(0).text().isBlank()) continue;

            String link = row.select("a[href*=game_type]").attr("href");
            String gameType = find(GAME_TYPE, link).orElse("01");
            String gameNo = find(GAME_NO, link).orElse(null);
            if ("10".equals(gameType) || gameNo == null) continue;        // 올스타전 / 경기번호 없음

            found++;
            String sourceKey = "wkbl-" + season + "-" + gameType + "-" + gameNo;
            if (gameRepository.existsBySourceKey(sourceKey)) { skipped++; continue; }

            // 앞 = 홈, 뒤 = 원정
            Optional<Team> home = team(names.get(0).text());
            Optional<Team> away = team(names.get(1).text());
            if (home.isEmpty() || away.isEmpty()) {
                log.warn("모르는 팀이라 건너뜀: {} vs {} ({})", names.get(0).text(), names.get(1).text(), sourceKey);
                continue;
            }

            Elements tds = row.select("> td");
            boolean regular = "01".equals(gameType);

            gameRepository.save(Game.builder()
                    .league(League.WKBL)
                    .gameDate(LocalDate.parse(row.id(), YMD))
                    .startTime(time(tds.size() > 3 ? tds.get(3).text() : ""))
                    .homeTeam(home.get())
                    .awayTeam(away.get())
                    .homeScore(Integer.parseInt(scores.get(0).text().trim()))
                    .awayScore(Integer.parseInt(scores.get(1).text().trim()))
                    .stadium(tds.size() > 2 ? tds.get(2).text() : null)
                    .series(regular ? Series.REGULAR : Series.POST)
                    .note(regular ? null : "PO")
                    .sourceKey(sourceKey)
                    .build());
            saved++;
        }
        return new CollectResult(League.WKBL.getCode(), found, saved, skipped);
    }

    private Optional<Team> team(String name) {
        return teamRepository.findByLeagueAndShortName(League.WKBL, name.trim());
    }

    private static Optional<String> find(Pattern p, String s) {
        Matcher m = p.matcher(s);
        return m.find() ? Optional.of(m.group(1)) : Optional.empty();
    }

    private static LocalTime time(String s) {
        try {
            return LocalTime.parse(s.trim());   // "19:00"
        } catch (Exception e) {
            return null;
        }
    }
}
