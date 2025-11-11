package com.book.booksoop.controller;


import com.book.booksoop.entity.OrderItem;
import com.book.booksoop.service.IOrderItemService;
import com.book.booksoop.utils.AjaxJson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 订单项表 前端控制器
 * </p>
 *
 * @author 
 * @since 2025-11-10
 */
@RestController
@RequestMapping("/order-item")
public class OrderItemController {
    
    @Autowired
    private IOrderItemService orderItemService;

    @GetMapping("/list")
    public AjaxJson list() {
        return AjaxJson.getSuccessData(orderItemService.list());
    }

    @PutMapping("/add")
    public AjaxJson add(@RequestBody OrderItem orderItem) {
        return AjaxJson.getSuccessData(orderItemService.save(orderItem));
    }

    @DeleteMapping("/delete")
    public AjaxJson delete(@RequestBody OrderItem orderItem) {
        return AjaxJson.getSuccessData(orderItemService.removeById(orderItem));
    }

    @PutMapping("/update")
    public AjaxJson update(@RequestBody OrderItem orderItem) {
        return AjaxJson.getSuccessData(orderItemService.updateById(orderItem));
    }
    
    @GetMapping("/get")
    public AjaxJson get(@RequestParam Integer id) {
        return AjaxJson.getSuccessData(orderItemService.getById(id));
    }

}