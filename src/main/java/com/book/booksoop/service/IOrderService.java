package com.book.booksoop.service;

import com.book.booksoop.entity.Order;
import com.baomidou.mybatisplus.extension.service.IService;
import com.book.booksoop.vo.OrderVO;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 订单表 服务类
 * </p>
 *
 * @author 
 * @since 2025-11-10
 */
public interface IOrderService extends IService<Order> {

    /**
     * 创建订单（从购物车）
     * @param userId 用户ID
     * @param addressId 地址ID
     * @param cartIds 购物车商品ID列表
     * @param payType 支付方式
     * @return 订单ID
     */
    Integer createOrder(Integer userId, Integer addressId, List<Integer> cartIds, Integer payType);

    /**
     * 创建订单（直接购买）
     * @param userId 用户ID
     * @param addressId 地址ID
     * @param bookIds 图书ID列表
     * @param quantities 对应数量列表
     * @param payType 支付方式
     * @return 订单ID
     */
    Integer createOrder(Integer userId, Integer addressId, List<Integer> bookIds, List<Integer> quantities, Integer payType);

    /**
     * 获取用户订单列表
     * @param userId 用户ID
     * @param orderStatus 订单状态（可选）
     * @return 订单列表
     */
    List<OrderVO> getOrderList(Integer userId, Integer orderStatus);

    /**
     * 获取订单详情
     * @param orderId 订单ID
     * @param userId 用户ID
     * @return 订单详情
     */
    OrderVO getOrderDetail(Integer orderId, Integer userId);

    /**
     * 取消订单
     * @param orderId 订单ID
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean cancelOrder(Integer orderId, Integer userId);

    /**
     * 支付订单
     * @param orderId 订单ID
     * @param userId 用户ID
     * @param payInfo 支付信息
     * @return 是否成功
     */
    boolean payOrder(Integer orderId, Integer userId, Map<String, String> payInfo);

    /**
     * 确认收货
     * @param orderId 订单ID
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean confirmReceipt(Integer orderId, Integer userId);

    /**
     * 删除订单
     * @param orderId 订单ID
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean deleteOrder(Integer orderId, Integer userId);

    /**
     * 管理员获取订单列表
     * @param params 查询参数
     * @return 订单列表
     */
    List<OrderVO> getAdminOrderList(Map<String, Object> params);

    /**
     * 管理员更新订单状态
     * @param orderId 订单ID
     * @param orderStatus 新状态
     * @return 是否成功
     */
    boolean updateOrderStatus(Integer orderId, Integer orderStatus);
}
