package com.book.booksoop.service.impl;

import com.book.booksoop.entity.Book;
import com.book.booksoop.entity.BookCategory;
import com.book.booksoop.mapper.BookMapper;
import com.book.booksoop.mapper.BookCategoryMapper;
import com.book.booksoop.service.IBookService;
import com.book.booksoop.vo.BookVO;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 图书信息表 服务实现类
 * </p>
 *
 * @author 
 * @since 2025-11-10
 */
@Service
public class BookServiceImpl extends ServiceImpl<BookMapper, Book> implements IBookService {

    @Autowired
    private BookCategoryMapper bookCategoryMapper;

    @Override
    public List<BookVO> getBookList() {
        List<Book> books = this.list();
        return convertToBookVOList(books);
    }

    @Override
    public List<BookVO> getBooksByCategory(Integer categoryId) {
        QueryWrapper<Book> wrapper = new QueryWrapper<>();
        wrapper.eq("category_id", categoryId);
        List<Book> books = this.list(wrapper);
        return convertToBookVOList(books);
    }

    @Override
    public BookVO getBookDetail(Integer bookId) {
        Book book = this.getById(bookId);
        if (book != null) {
            return convertToBookVO(book);
        }
        return null;
    }

    @Override
    public List<BookVO> searchBooks(String keyword) {
        QueryWrapper<Book> wrapper = new QueryWrapper<>();
        wrapper.like("book_name", keyword).or().like("author", keyword).or().like("publisher", keyword);
        List<Book> books = this.list(wrapper);
        return convertToBookVOList(books);
    }

    @Transactional
    @Override
    public boolean updateStock(Integer bookId, Integer quantity) {
        Book book = this.getById(bookId);
        if (book != null && book.getStock() >= quantity) {
            book.setStock(book.getStock() - quantity);
            return this.updateById(book);
        }
        return false;
    }

    // 辅助方法：将Book实体转换为BookVO
    private BookVO convertToBookVO(Book book) {
        BookVO bookVO = new BookVO();
        bookVO.setBookId(book.getBookId());
        bookVO.setBookName(book.getBookName());
        bookVO.setCategoryId(book.getCategoryId());
        bookVO.setAuthor(book.getAuthor());
        bookVO.setPublisher(book.getPublisher());
        bookVO.setPrice(book.getPrice());
        bookVO.setStock(book.getStock());
        bookVO.setCoverImage(book.getCoverImage());
        bookVO.setDescription(book.getDescription());

        // 获取分类名称
        BookCategory category = bookCategoryMapper.selectById(book.getCategoryId());
        if (category != null) {
            bookVO.setCategoryName(category.getCategoryName());
        }

        return bookVO;
    }

    // 辅助方法：批量转换
    private List<BookVO> convertToBookVOList(List<Book> books) {
        List<BookVO> bookVOList = new ArrayList<>();
        for (Book book : books) {
            bookVOList.add(convertToBookVO(book));
        }
        return bookVOList;
    }
}
