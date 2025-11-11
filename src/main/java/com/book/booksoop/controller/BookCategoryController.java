package com.book.booksoop.controller;


import com.book.booksoop.entity.BookCategory;
import com.book.booksoop.service.IBookCategoryService;
import com.book.booksoop.utils.AjaxJson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 图书分类表 前端控制器
 * </p>
 *
 * @author 
 * @since 2025-11-10
 */
@RestController
@RequestMapping("/category")
public class BookCategoryController {
    
    @Autowired
    private IBookCategoryService bookCategoryService;

    @GetMapping("/list")
    public AjaxJson list() {
        return AjaxJson.getSuccessData(bookCategoryService.list());
    }

    @PutMapping("/add")
    public AjaxJson add(@RequestBody BookCategory bookCategory) {
        return AjaxJson.getSuccessData(bookCategoryService.save(bookCategory));
    }

    @DeleteMapping("/delete")
    public AjaxJson delete(@RequestBody BookCategory bookCategory) {
        return AjaxJson.getSuccessData(bookCategoryService.removeById(bookCategory));
    }

    @PutMapping("/update")
    public AjaxJson update(@RequestBody BookCategory bookCategory) {
        return AjaxJson.getSuccessData(bookCategoryService.updateById(bookCategory));
    }
    
    @GetMapping("/get")
    public AjaxJson get(@RequestParam Integer id) {
        return AjaxJson.getSuccessData(bookCategoryService.getById(id));
    }
    
    /**
     * 获取顶级分类
     */
    @GetMapping("/top")
    public AjaxJson getTopCategories() {
        // 简单返回所有分类作为顶级分类
        // 实际项目中可以根据parentId=0或null来筛选顶级分类
        return AjaxJson.getSuccessData(bookCategoryService.list());
    }

}