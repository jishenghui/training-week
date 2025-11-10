package com.book.booksoop.service.impl;

import com.book.booksoop.entity.BookCategory;
import com.book.booksoop.mapper.BookCategoryMapper;
import com.book.booksoop.service.IBookCategoryService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 图书分类表 服务实现类
 * </p>
 *
 * @author 
 * @since 2025-11-10
 */
@Service
public class BookCategoryServiceImpl extends ServiceImpl<BookCategoryMapper, BookCategory> implements IBookCategoryService {

}
