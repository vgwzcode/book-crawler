package com.example.bookcrawler.crawler;

import com.example.bookcrawler.entity.Book;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.ArrayList;
import java.util.List;

/**
 * 只干一件事：把一页 HTML 变成一堆 Book 对象。
 *
 * 这是全项目最容易失效的地方 —— 对方页面结构一变，选择器就取不到东西。
 * 所以每个字段都单独容错，某一本没价格也不会让整页失败。
 */
public class DoubanParser {

    public static List<Book> parse(Document doc) {
        // 选择器三级兜底：真实页面用第一种，另外两种是备用
        Elements items = doc.select("li.subject-item");
        if (items.isEmpty()) {
            items = doc.select("div.subject-item");
        }
        if (items.isEmpty()) {
            items = doc.select("div.item, li.item");
        }

        List<Book> books = new ArrayList<>();
        for (Element item : items) {
            Book book = parseOne(item);
            // 连书名都取不到的，属于无效条目，直接丢
            if (book != null && book.getTitle() != null && !book.getTitle().isBlank()) {
                books.add(book);
            }
        }
        return books;
    }

    private static Book parseOne(Element item) {
        try {
            Book book = new Book();

            // 详情页链接：既是 source_url（去重依据），也是"爬出来能点回去"的证明
            Element a = item.selectFirst("div.info h2 a, h2 a, .title a");
            if (a == null) {
                return null;
            }
            // 优先取 title 属性：页面上显示的书名可能会被省略号截断
            String title = a.attr("title");
            book.setTitle(isBlank(title) ? a.text().trim() : title.trim());
            book.setSourceUrl(a.attr("abs:href").isEmpty() ? a.attr("href") : a.attr("abs:href"));

            // 封面
            Element img = item.selectFirst("div.pic img, img");
            if (img != null) {
                book.setCoverUrl(img.attr("src"));
            }

            // pub 这一行的格式不固定：
            //   国产书：余华 / 作家出版社 / 2012-8 / 28.00元
            //   翻译书：[日] 叶真中显 / 林佩瑾 / 北京联合出版公司 / 2020-1 / 49.80元
            // 所以不能死取下标 1，要去掉"年份"和"价格"之后，取剩下的最后一个当出版社
            Element pub = item.selectFirst("div.pub, .pub");
            if (pub != null) {
                String[] parts = pub.text().split("/");
                if (parts.length > 0) {
                    book.setAuthor(parts[0].trim());
                }
                String publisher = null;
                for (int i = 1; i < parts.length; i++) {
                    String part = parts[i].trim();
                    if (part.isEmpty()) {
                        continue;
                    }
                    // 年份形如 2012-8 / 2020 / 2019-11；价格形如 28.00元 / NTD 350 / 55.00
                    // 这几种都不是出版社，直接跳过
                    if (part.matches("\\d{4}(-\\d{1,2})?.*")
                            || part.contains("元")
                            || part.matches(".*(NTD|HKD|TWD|USD|GBP|EUR).*")
                            || part.matches("[\\d\\s.,]+")) {
                        continue;
                    }
                    publisher = part;
                }
                book.setPublisher(publisher);
            }

            // 评分：有的书没有评分，这里保持 null，不要写成 0
            Element rating = item.selectFirst("span.rating_nums, .rating_nums");
            if (rating != null && !isBlank(rating.text())) {
                try {
                    book.setRating(Double.valueOf(rating.text().trim()));
                } catch (NumberFormatException ignored) {
                    // 评分格式异常就当没有，不影响这条记录入库
                }
            }

            // 简介
            Element intro = item.selectFirst("div.info p, p.intro");
            if (intro != null) {
                String text = intro.text().trim();
                // 截断，避免把超长文本塞进 varchar(500)
                book.setIntro(text.length() > 200 ? text.substring(0, 200) : text);
            }

            return book;
        } catch (Exception e) {
            // 单条解析失败不能影响整页
            return null;
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}