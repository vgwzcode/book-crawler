package com.example.bookcrawler.mapper;

import com.example.bookcrawler.entity.Book;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 图书数据访问接口。
 * 这里只有方法签名，没有方法体 —— 具体 SQL 写在 resources/mapper/BookMapper.xml 里。
 */
@Mapper
public interface BookMapper {

    /** 按关键词统计总数（关键词为空就是全部） */
    int countBooks(@Param("keyword") String keyword);

    /** 按关键词分页查列表 */
    List<Book> selectBooks(@Param("keyword") String keyword,
                           @Param("offset") int offset,
                           @Param("size") int size);

    /**
     * 插入一条，重复则忽略。
     * 靠数据库上的唯一键 uk_source_url 实现：同一个详情页地址插第二次不报错，返回 0。
     * 返回值 1 = 真的插进去了，0 = 已存在被跳过。
     */
    int insertIgnore(Book book);

    /** 写一条采集日志 */
    int insertLog(@Param("durationMs") long durationMs,
                  @Param("totalCount") int totalCount,
                  @Param("successCount") int successCount,
                  @Param("skipCount") int skipCount,
                  @Param("failCount") int failCount,
                  @Param("message") String message);
}