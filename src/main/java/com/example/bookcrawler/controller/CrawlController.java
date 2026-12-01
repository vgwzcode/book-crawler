package com.example.bookcrawler.controller;

import com.example.bookcrawler.service.CrawlService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 采集接口。整个项目只有这一个入口能触发抓取，且参数受控。
 */
@RestController
@RequestMapping("/api/crawl")
public class CrawlController {

    private final CrawlService crawlService;

    public CrawlController(CrawlService crawlService) {
        this.crawlService = crawlService;
    }

    /**
     * 启动采集。
     * 请求体：{"tag":"小说","pages":2}   （1 页 = 20 条，最多 10 页）
     */
    @PostMapping("/start")
    public Map<String, Object> start(@RequestBody(required = false) Map<String, Object> body) {
        String tag = "小说";
        int pages = 2;

        if (body != null) {
            Object tagValue = body.get("tag");
            if (tagValue instanceof String s && !s.isBlank()) {
                tag = s.trim();
            }
            Object pagesValue = body.get("pages");
            if (pagesValue instanceof Number n) {
                pages = n.intValue();
            }
        }

        // 手工校验：单次最多 10 页，防止误操作把对方站点打崩
        if (pages < 1 || pages > 10) {
            throw new IllegalArgumentException("页数只能是 1 到 10 之间");
        }

        return crawlService.crawl(tag, pages);
    }
}