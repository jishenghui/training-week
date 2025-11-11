package com.book.booksoop.service;

import com.book.booksoop.entity.BookCategory;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 图书分类表 服务类
 * </p>
 *
 * @author 
 * @since 2025-11-10
 */
public interface IBookCategoryService extends IService<BookCategory> {

    /**
     * 根据父分类ID获取子分类列表
     * @param parentId 父分类ID
     * @return 子分类列表
     */
    List<BookCategory> getChildCategories(Integer parentId);
}
