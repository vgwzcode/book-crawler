package com.example.bookcrawler;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 启动类。
 *
 * @MapperScan 告诉 MyBatis：mapper 包下的接口不用写实现类，
 * 由 MyBatis 在运行时动态生成代理对象。少这一行会报
 * "No qualifying bean of type 'BookMapper'"。
 */
@SpringBootApplication
@MapperScan("com.example.bookcrawler.mapper")
public class BookCrawlerApplication {

    public static void main(String[] args) {
        SpringApplication.run(BookCrawlerApplication.class, args);
    }
}