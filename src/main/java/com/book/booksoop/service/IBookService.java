package com.book.booksoop.service;

import com.book.booksoop.entity.Book;
import com.book.booksoop.vo.BookVO;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * <p>
 * 图书信息表 服务类
 * </p>
 *
 * @author 
 * @since 2025-11-10
 */
public interface IBookService extends IService<Book> {

    /**
     * 获取图书列表，包含分类信息
     */
    List<BookVO> getBookList();
    
    /**
     * 根据分类ID获取图书列表
     */
    List<BookVO> getBooksByCategory(Integer categoryId);
    
    /**
     * 根据ID获取图书详情
     */
    BookVO getBookDetail(Integer bookId);
    
    /**
     * 搜索图书
     */
    List<BookVO> searchBooks(String keyword);
    
    /**
     * 检查并更新库存
     */
    boolean updateStock(Integer bookId, Integer quantity);
}
