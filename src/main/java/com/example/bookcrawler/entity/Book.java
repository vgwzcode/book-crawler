package com.example.bookcrawler.entity;

import java.time.LocalDateTime;

/**
 * 图书实体，一张记录对应数据库 tb_book 的一行。
 *
 * 字段类型都用包装类（Double 而不是 double），因为数据库里的评分可能为 NULL，
 * 用基本类型会被自动填成 0.0，前端就会显示"评分 0 分"这种假数据。
 */
public class Book {

    private Long id;
    private String title;      // 书名
    private String author;     // 作者
    private String publisher;  // 出版社
    private Double rating;     // 评分
    private String intro;      // 简介
    private String coverUrl;   // 封面图地址
    private String sourceUrl;  // 详情页地址，唯一键，用来去重
    private LocalDateTime crawlTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public String getIntro() {
        return intro;
    }

    public void setIntro(String intro) {
        this.intro = intro;
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public void setCoverUrl(String coverUrl) {
        this.coverUrl = coverUrl;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public LocalDateTime getCrawlTime() {
        return crawlTime;
    }

    public void setCrawlTime(LocalDateTime crawlTime) {
        this.crawlTime = crawlTime;
    }
}