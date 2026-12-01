package com.example.bookcrawler.service;

import com.example.bookcrawler.dto.BookVO;
import com.example.bookcrawler.mapper.BookMapper;
import com.example.bookcrawler.entity.Book;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 图书业务层：只做两件事 —— 参数纠错 + Entity 转 DTO。
 */
@Service
public class BookService {

    private final BookMapper bookMapper;

    // 构造器注入（比 @Autowired 字段注入更好测试，也是规范写法）
    public BookService(BookMapper bookMapper) {
        this.bookMapper = bookMapper;
    }

    /**
     * 分页查询。
     * 参数纠错放在这里而不是 Controller：业务规则属于 Service 层，这是三层架构的边界。
     */
    public Map<String, Object> list(int pageNum, int pageSize, String keyword) {
        if (pageNum < 1) {
            pageNum = 1;
        }
        // 每页最多 50 条，防止 pageSize=999999 把数据库打爆
        if (pageSize < 1 || pageSize > 50) {
            pageSize = 10;
        }
        String kw = (keyword == null) ? null : keyword.trim();

        int total = bookMapper.countBooks(kw);
        int offset = (pageNum - 1) * pageSize;

        // 总数为 0 时直接返回空列表，不用再去查一次数据库
        List<BookVO> list = new ArrayList<>();
        if (total > 0) {
            for (Book book : bookMapper.selectBooks(kw, offset, pageSize)) {
                list.add(toVO(book));
            }
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("total", total);
        data.put("pageNum", pageNum);
        data.put("pageSize", pageSize);
        data.put("list", list);
        return data;
    }

    /** Entity -> VO：只挑前端需要的字段 */
    private BookVO toVO(Book book) {
        BookVO vo = new BookVO();
        vo.setId(book.getId());
        vo.setTitle(book.getTitle());
        vo.setAuthor(book.getAuthor());
        vo.setPublisher(book.getPublisher());
        vo.setRating(book.getRating());
        vo.setIntro(book.getIntro());
        return vo;
    }
}