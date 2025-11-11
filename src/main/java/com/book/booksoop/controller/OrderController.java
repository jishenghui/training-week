package com.book.booksoop.controller;


import com.book.booksoop.entity.Order;
import com.book.booksoop.service.IOrderService;
import com.book.booksoop.utils.AjaxJson;
import com.book.booksoop.utils.UserContext;
import com.book.booksoop.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 订单表 前端控制器
 * </p>
 *
 * @author 
 * @since 2025-11-10
 */
@RestController
@RequestMapping("/order")
public class OrderController {
    
    @Autowired
    private IOrderService orderService;

    /**
     * 创建订单
     */
    @PostMapping("/create")
    public AjaxJson createOrder(@RequestBody Map<String, Object> requestData) {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return AjaxJson.getNotLogin();
        }

        Integer userId = currentUser.getUserId();
        Integer addressId = (Integer) requestData.get("addressId");
        List<Integer> cartIds = (List<Integer>) requestData.get("cartIds");
        Integer payType = (Integer) requestData.get("payType");

        if (addressId == null || cartIds == null || cartIds.isEmpty() || payType == null) {
            return AjaxJson.getError("参数错误");
        }

        try {
            Integer orderId = orderService.createOrder(userId, addressId, cartIds, payType);
            return AjaxJson.getSuccessData(orderId);
        } catch (Exception e) {
            return AjaxJson.getError(e.getMessage());
        }
    }

    /**
     * 获取用户订单列表
     */
    @GetMapping("/list")
    public AjaxJson getOrderList(@RequestParam(required = false) Integer orderStatus) {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return AjaxJson.getNotLogin();
        }

        return AjaxJson.getSuccessData(orderService.getOrderList(currentUser.getUserId(), orderStatus));
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/detail/{orderId}")
    public AjaxJson getOrderDetail(@PathVariable Integer orderId) {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return AjaxJson.getNotLogin();
        }

        return AjaxJson.getSuccessData(orderService.getOrderDetail(orderId, currentUser.getUserId()));
    }

    /**
     * 取消订单
     */
    @PutMapping("/cancel/{orderId}")
    public AjaxJson cancelOrder(@PathVariable Integer orderId) {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return AjaxJson.getNotLogin();
        }

        boolean result = orderService.cancelOrder(orderId, currentUser.getUserId());
        return result ? AjaxJson.getSuccess("取消订单成功") : AjaxJson.getError("取消订单失败");
    }

    /**
     * 支付订单
     */
    @PostMapping("/pay/{orderId}")
    public AjaxJson payOrder(@PathVariable Integer orderId, @RequestBody Map<String, String> payInfo) {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return AjaxJson.getNotLogin();
        }

        boolean result = orderService.payOrder(orderId, currentUser.getUserId(), payInfo);
        return result ? AjaxJson.getSuccess("支付成功") : AjaxJson.getError("支付失败");
    }

    /**
     * 确认收货
     */
    @PutMapping("/confirm/{orderId}")
    public AjaxJson confirmReceipt(@PathVariable Integer orderId) {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return AjaxJson.getNotLogin();
        }

        boolean result = orderService.confirmReceipt(orderId, currentUser.getUserId());
        return result ? AjaxJson.getSuccess("确认收货成功") : AjaxJson.getError("确认收货失败");
    }

    /**
     * 删除订单
     */
    @DeleteMapping("/delete/{orderId}")
    public AjaxJson deleteOrder(@PathVariable Integer orderId) {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return AjaxJson.getNotLogin();
        }

        boolean result = orderService.deleteOrder(orderId, currentUser.getUserId());
        return result ? AjaxJson.getSuccess("删除订单成功") : AjaxJson.getError("删除订单失败");
    }

    /**
     * 管理员：获取所有订单列表
     */
    @GetMapping("/admin/list")
    public AjaxJson getAdminOrderList(@RequestParam Map<String, Object> params) {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return AjaxJson.getNotLogin();
        }

        // 检查是否是管理员
        if (!"admin".equals(currentUser.getRole())) {
            return AjaxJson.getError("无权限");
        }

        return AjaxJson.getSuccessData(orderService.getAdminOrderList(params));
    }

    /**
     * 管理员：更新订单状态
     */
    @PutMapping("/admin/updateStatus/{orderId}")
    public AjaxJson updateOrderStatus(@PathVariable Integer orderId, @RequestBody Map<String, Integer> requestData) {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return AjaxJson.getNotLogin();
        }

        // 检查是否是管理员
        if (!"admin".equals(currentUser.getRole())) {
            return AjaxJson.getError("无权限");
        }

        Integer orderStatus = requestData.get("orderStatus");
        if (orderStatus == null) {
            return AjaxJson.getError("参数错误");
        }

        boolean result = orderService.updateOrderStatus(orderId, orderStatus);
        return result ? AjaxJson.getSuccess("更新状态成功") : AjaxJson.getError("更新状态失败");
    }

}