package com.recap26.api.collector;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

/** 수동 수집용 (나중에 관리자만 쓰게 막을 예정) */
@RestController
@RequestMapping("/admin/collect")
@RequiredArgsConstructor
public class CollectController {

    private final WkblCollector wkblCollector;

    /** 2026년에 해당하는 WKBL 월 목록: 2025-26 시즌(046) 1~4월 + 2026-27 시즌(047) 11~12월 */
    private static final List<String[]> WKBL_2026 = List.of(
            new String[]{"046", "202601"}, new String[]{"046", "202602"},
            new String[]{"046", "202603"}, new String[]{"046", "202604"},
            new String[]{"047", "202611"}, new String[]{"047", "202612"}
    );

    /** 한 달만: POST /admin/collect/wkbl?season=047&ym=202612 */
    @PostMapping(value = "/wkbl", params = {"season", "ym"})
    public CollectResult wkblMonth(@RequestParam String season, @RequestParam String ym) throws IOException {
        return wkblCollector.collectMonth(season, ym);
    }

    /** 2026년 전체: POST /admin/collect/wkbl */
    @PostMapping("/wkbl")
    public CollectResult wkbl2026() throws IOException, InterruptedException {
        CollectResult total = new CollectResult("wkbl", 0, 0, 0);
        for (String[] m : WKBL_2026) {
            total = total.plus(wkblCollector.collectMonth(m[0], m[1]));
            Thread.sleep(1000);   // 사이트에 부담 안 주게 1초씩 쉬기
        }
        return total;
    }
}
