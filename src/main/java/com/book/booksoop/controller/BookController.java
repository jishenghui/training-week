package com.book.booksoop.controller;


import com.book.booksoop.entity.Book;
import com.book.booksoop.service.IBookService;
import com.book.booksoop.utils.AjaxJson;
import com.book.booksoop.utils.ImageUploadUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * <p>
 * 图书信息表 前端控制器
 * </p>
 *
 * @author 
 * @since 2025-11-10
 */
@RestController
@RequestMapping("/book")
public class BookController {
    
    @Autowired
    private IBookService bookService;

    @GetMapping("/list")
    public AjaxJson list() {
        return AjaxJson.getSuccessData(bookService.getBookList());
    }

    @GetMapping("/category/{categoryId}")
    public AjaxJson getByCategory(@PathVariable Integer categoryId) {
        return AjaxJson.getSuccessData(bookService.getBooksByCategory(categoryId));
    }

    @GetMapping("/detail/{id}")
    public AjaxJson getDetail(@PathVariable Integer id) {
        return AjaxJson.getSuccessData(bookService.getBookDetail(id));
    }

    @GetMapping("/search")
    public AjaxJson search(@RequestParam String keyword) {
        return AjaxJson.getSuccessData(bookService.searchBooks(keyword));
    }

    @PutMapping("/add")
    public AjaxJson add(@RequestBody Book book) {
        boolean result = bookService.save(book);
        return result ? AjaxJson.getSuccess("添加成功") : AjaxJson.getError("添加失败");
    }

    @DeleteMapping("/delete/{id}")
    public AjaxJson delete(@PathVariable Integer id) {
        boolean result = bookService.removeById(id);
        return result ? AjaxJson.getSuccess("删除成功") : AjaxJson.getError("删除失败");
    }

    @PutMapping("/update")
    public AjaxJson update(@RequestBody Book book) {
        boolean result = bookService.updateById(book);
        return result ? AjaxJson.getSuccess("更新成功") : AjaxJson.getError("更新失败");
    }
    
    @GetMapping("/get/{id}")
    public AjaxJson get(@PathVariable Integer id) {
        return AjaxJson.getSuccessData(bookService.getBookDetail(id));
    }
    
    /**
     * 获取热门图书
     */
    @GetMapping("/hot")
    public AjaxJson getHotBooks(@RequestParam(defaultValue = "6") Integer limit) {
        // 这里简单返回前limit本图书作为热门图书
        // 实际项目中可以根据销量、浏览量等指标来确定热门图书
        return AjaxJson.getSuccessData(bookService.list().stream().limit(limit).toList());
    }
    
    /**
     * 获取推荐图书
     */
    @GetMapping("/recommended")
    public AjaxJson getRecommendedBooks(@RequestParam(defaultValue = "6") Integer limit) {
        // 这里简单返回前limit本图书作为推荐图书
        // 实际项目中可以根据用户偏好、浏览历史等指标来确定推荐图书
        return AjaxJson.getSuccessData(bookService.list().stream().limit(limit).toList());
    }
    
    /**
     * 上传图书封面
     * @param file 封面图片文件
     * @return
     */
    @PostMapping(value = "/upload/cover", consumes = "multipart/form-data")
    public AjaxJson uploadCover(@RequestParam(value = "file", required = false) MultipartFile file) {
        // 检查文件是否存在
        if (file == null || file.isEmpty()) {
            return AjaxJson.getError("上传文件不能为空，请确保选择了有效的文件");
        }

        try {
            // 上传封面图片并获取保存的文件名
            String fileName = ImageUploadUtil.uploadImage(file, "images/");
            return AjaxJson.getSuccessData(fileName);
        } catch (IOException e) {
            e.printStackTrace();
            return AjaxJson.getError("封面上传失败: " + e.getMessage());
        }
    }

}