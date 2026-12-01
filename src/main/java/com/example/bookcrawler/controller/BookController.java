package com.example.bookcrawler.controller;

import com.example.bookcrawler.service.BookService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 图书接口。Controller 只负责接参数、调 Service、返回结果，不写业务逻辑。
 */
@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    /**
     * 列表 + 搜索 + 分页。
     * 示例：/api/books?pageNum=1&pageSize=10&keyword=余华
     */
    @GetMapping
    public Map<String, Object> list(@RequestParam(defaultValue = "1") int pageNum,
                                    @RequestParam(defaultValue = "10") int pageSize,
                                    @RequestParam(required = false) String keyword) {
        return bookService.list(pageNum, pageSize, keyword);
    }
}