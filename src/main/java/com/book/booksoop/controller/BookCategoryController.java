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
@RequestMapping("/bookCategory")
public class BookCategoryController {
    
    @Autowired
    private IBookCategoryService bookCategoryService;

    @GetMapping("/list")
    public AjaxJson list() {
        return AjaxJson.getSuccessData(bookCategoryService.list());
    }

    @PostMapping("/add")
    public AjaxJson add(@RequestBody BookCategory bookCategory) {
        return AjaxJson.getSuccessData(bookCategoryService.save(bookCategory));
    }

    @DeleteMapping("/delete/{id}")
    public AjaxJson delete(@PathVariable Integer id) {
        return AjaxJson.getSuccessData(bookCategoryService.removeById(id));
    }

    @PutMapping("/update")
    public AjaxJson update(@RequestBody BookCategory bookCategory) {
        return AjaxJson.getSuccessData(bookCategoryService.updateById(bookCategory));
    }
    
    @GetMapping("/get/{id}")
    public AjaxJson get(@PathVariable Integer id) {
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
    
    /**
     * 根据父分类ID获取子分类列表
     */
    @GetMapping("/child/{parentId}")
    public AjaxJson getChildCategories(@PathVariable Integer parentId) {
        return AjaxJson.getSuccessData(bookCategoryService.getChildCategories(parentId));
    }

}