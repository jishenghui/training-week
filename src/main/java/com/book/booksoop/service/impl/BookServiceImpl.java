package com.book.booksoop.service.impl;

import com.book.booksoop.entity.Book;
import com.book.booksoop.mapper.BookMapper;
import com.book.booksoop.service.IBookService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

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

}
