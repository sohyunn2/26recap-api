package com.recap26.api.collector;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class CollectScheduler {
    private static final ZoneId KST = ZoneId.of("Asia/Seoul");
    private static final DateTimeFormatter YM = DateTimeFormatter.ofPattern("yyyyMM");

    private final WkblCollector wkblCollector;

    @Scheduled(cron = "0 0 5 * * *", zone = "Asia/Seoul")
    public void collectDaily() {
        YearMonth now = YearMonth.now(KST);
        for (YearMonth ym : List.of(now.minusMonths(1), now)) {
            try {
                CollectResult r = wkblCollector.collectMonth(WkblCollector.seasonOf(ym), ym.format(YM));
                log.info("[자동수집] WKBL {} -> 찾음 {}, 저장 {}, 건너뜀 {}", ym, r.found(), r.saved(), r.skipped());
            } catch (IOException e) {
                log.warn("[자동수집] WKBL {} 실패: {}", ym, e.getMessage());
            }
        }
    }
}
