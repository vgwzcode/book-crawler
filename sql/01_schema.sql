CREATE DATABASE IF NOT EXISTS book_crawler
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

USE book_crawler;

-- 业务表：爬到的书存这里
CREATE TABLE IF NOT EXISTS tb_book (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    title       VARCHAR(120) NOT NULL                COMMENT '书名',
    author      VARCHAR(120)                         COMMENT '作者',
    publisher   VARCHAR(120)                         COMMENT '出版社',
    rating      DECIMAL(3,1)                         COMMENT '评分，可能为空',
    intro       VARCHAR(500)                         COMMENT '简介',
    cover_url   VARCHAR(255)                         COMMENT '封面图地址',
    source_url  VARCHAR(255) NOT NULL                COMMENT '详情页地址，去重依据',
    crawl_time  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '入库时间',
    PRIMARY KEY (id),
    -- 唯一键：同一个详情页地址只能有一条，这是"去重"的物理兜底
    UNIQUE KEY uk_source_url (source_url),
    KEY idx_title (title)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '图书表';

-- 日志表：每采一次记一条，能看到成功多少、跳过多少
CREATE TABLE IF NOT EXISTS tb_crawl_log (
    id            BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    duration_ms   BIGINT                        COMMENT '耗时毫秒',
    total_count   INT DEFAULT 0                 COMMENT '本次解析出多少条',
    success_count INT DEFAULT 0                 COMMENT '新增入库多少条',
    skip_count    INT DEFAULT 0                 COMMENT '重复跳过多少条',
    fail_count    INT DEFAULT 0                 COMMENT '失败多少条',
    message       VARCHAR(255)                  COMMENT '结果说明',
    create_time   DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '采集日志表';