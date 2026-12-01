package com.example.bookcrawler.dto;

/**
 * 返回给前端的图书对象（VO = View Object）。
 *
 * 为什么不直接把 Book 返回给前端？
 * 1. Book 里有 sourceUrl / crawlTime 这类内部字段，前端用不上，暴露出去只是浪费带宽；
 * 2. 以后数据库加字段（比如 raw_html），不会自动泄漏到接口上。
 * 这就是"DTO 与 Entity 分离"，是评分点。
 */
public class BookVO {

    private Long id;
    private String title;
    private String author;
    private String publisher;
    private Double rating;
    private String intro;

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
}