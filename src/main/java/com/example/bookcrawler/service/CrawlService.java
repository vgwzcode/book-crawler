package com.example.bookcrawler.service;

import com.example.bookcrawler.crawler.DoubanParser;
import com.example.bookcrawler.entity.Book;
import com.example.bookcrawler.mapper.BookMapper;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 采集业务层：翻页 -> 限速 -> 抓取 -> 解析 -> 去重入库 -> 写日志。
 */
@Service
public class CrawlService {

    private final BookMapper bookMapper;

    @Value("${crawl.interval-ms}")
    private long intervalMs;

    @Value("${crawl.timeout-ms}")
    private int timeoutMs;

    @Value("${crawl.user-agent}")
    private String userAgent;

    /** 防止用户连点"采集"按钮，同时跑两个任务把对方站点打崩 */
    private final AtomicBoolean running = new AtomicBoolean(false);

    public CrawlService(BookMapper bookMapper) {
        this.bookMapper = bookMapper;
    }

    public Map<String, Object> crawl(String tag, int pages) {
        // CAS 上锁：已经在跑就抛异常，让前端看到友好提示
        if (!running.compareAndSet(false, true)) {
            throw new IllegalStateException("已有采集任务正在执行，请稍后再试");
        }
        long begin = System.currentTimeMillis();
        int total = 0;
        int success = 0;
        int skip = 0;
        int fail = 0;
        String message = "正常完成";

        try {
            for (int page = 0; page < pages; page++) {
                String url = buildUrl(tag, page * 20);
                List<Book> books;
                try {
                    Document doc = fetchWithRetry(url);
                    books = DoubanParser.parse(doc);
                } catch (Exception e) {
                    // 这一页失败，记录后继续下一页，不要整个任务崩掉
                    fail += 20;
                    message = "第 " + (page + 1) + " 页抓取失败：" + e.getClass().getSimpleName();
                    continue;
                }

                total += books.size();
                for (Book book : books) {
                    // insert ignore 返回 1 = 新增，0 = 已存在被跳过
                    if (bookMapper.insertIgnore(book) > 0) {
                        success++;
                    } else {
                        skip++;
                    }
                }

                // 限速：每次请求之间必须停 1 秒，这是红线，不要为了跑得快删掉
                if (page < pages - 1) {
                    sleep(intervalMs);
                }
            }
        } finally {
            // 必须复位，否则一次异常之后就永远提示"正在采集中"
            running.set(false);
        }

        long duration = System.currentTimeMillis() - begin;
        bookMapper.insertLog(duration, total, success, skip, fail, message);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", total);
        result.put("success", success);
        result.put("skip", skip);
        result.put("fail", fail);
        result.put("durationMs", duration);
        result.put("message", message);
        return result;
    }

    /**
     * 只允许这一种受控的 URL 模板，不接受用户传任意地址
     * —— 这是合规红线：禁止"任意 URL 抓取"接口。
     */
    private String buildUrl(String tag, int start) {
        String encoded = URLEncoder.encode(tag, StandardCharsets.UTF_8);
        return "https://book.douban.com/tag/" + encoded + "?start=" + start + "&type=T";
    }

    /** 失败重试 3 次，每次之间等 1 秒 */
    private Document fetchWithRetry(String url) throws Exception {
        Exception last = null;
        for (int i = 1; i <= 3; i++) {
            try {
                return Jsoup.connect(url)
                        .userAgent(userAgent)      // 伪装成浏览器，否则容易被拦
                        .timeout(timeoutMs)        // 超时，避免线程被挂死
                        .followRedirects(true)
                        .get();
            } catch (Exception e) {
                last = e;
                if (i < 3) {
                    sleep(intervalMs);
                }
            }
        }
        throw last == null ? new IllegalStateException("抓取失败") : last;
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            // 恢复中断标记，不要写空 catch
            Thread.currentThread().interrupt();
        }
    }
}