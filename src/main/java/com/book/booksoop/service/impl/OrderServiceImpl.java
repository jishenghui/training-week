package com.book.booksoop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.book.booksoop.entity.*;
import com.book.booksoop.mapper.*;
import com.book.booksoop.service.IBookService;
import com.book.booksoop.service.IOrderService;
import com.book.booksoop.vo.OrderItemVO;
import com.book.booksoop.vo.OrderVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 订单表 服务实现类
 * </p>
 *
 * @author
 * @since 2025-11-10
 */
@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements IOrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private AddressMapper addressMapper;

    @Autowired
    private IBookService bookService;

    /**
     * 创建订单（从购物车，事务管理）
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer createOrder(Integer userId, Integer addressId, List<Integer> cartIds, Integer payType) {
        // 1. 验证地址是否存在
        Address address = addressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new RuntimeException("收货地址不存在");
        }

        // 2. 获取购物车商品列表
        List<Cart> cartList = cartMapper.selectBatchIds(cartIds);
        if (cartList.isEmpty()) {
            throw new RuntimeException("购物车商品不存在");
        }

        // 3. 计算订单金额和检查库存
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (Cart cart : cartList) {
            if (!cart.getUserId().equals(userId)) {
                throw new RuntimeException("购物车商品不属于当前用户");
            }

            Book book = bookMapper.selectById(cart.getBookId());
            if (book == null) {
                throw new RuntimeException("商品不存在");
            }

            if (book.getStock() < cart.getQuantity()) {
                throw new RuntimeException("商品" + book.getBookName() + "库存不足");
            }

            // 计算商品总价
            BigDecimal itemTotal = book.getPrice().multiply(BigDecimal.valueOf(cart.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);

            // 创建订单项
            OrderItem orderItem = new OrderItem();
            orderItem.setBookId(book.getBookId());
            orderItem.setBookName(book.getBookName());
            orderItem.setCoverImage(book.getCoverImage());
            orderItem.setPrice(book.getPrice());
            orderItem.setQuantity(cart.getQuantity());
            orderItem.setTotalPrice(itemTotal);
            orderItems.add(orderItem);
        }

        // 4. 创建订单
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setAddressId(addressId);
//        order.setReceiver(address.getReceiver());
//        order.setPhone(address.getPhone());
//        order.setFullAddress(address.getFullAddress());
        order.setTotalAmount(totalAmount);
        order.setFreight(BigDecimal.ZERO); // 免运费
        order.setPayType(payType);
        order.setOrderStatus(1); // 待付款
        order.setCreateTime(LocalDateTime.now());

        if (!save(order)) {
            throw new RuntimeException("创建订单失败");
        }

        // 5. 保存订单项
        for (OrderItem orderItem : orderItems) {
            orderItem.setOrderId(order.getOrderId());
            orderItemMapper.insert(orderItem);
        }

        // 6. 更新图书库存
        for (Cart cart : cartList) {
            bookService.updateStock(cart.getBookId(), -cart.getQuantity());
        }

        // 7. 删除购物车中的商品
        cartMapper.deleteBatchIds(cartIds);

        return order.getOrderId();
    }

    /**
     * 创建订单（直接购买，事务管理）
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer createOrder(Integer userId, Integer addressId, List<Integer> bookIds, List<Integer> quantities, Integer payType) {
        // 1. 验证地址是否存在
        Address address = addressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new RuntimeException("收货地址不存在");
        }

        // 2. 验证参数一致性
        if (bookIds.size() != quantities.size()) {
            throw new RuntimeException("图书ID和数量不匹配");
        }

        // 3. 计算订单金额和检查库存
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (int i = 0; i < bookIds.size(); i++) {
            Integer bookId = bookIds.get(i);
            Integer quantity = quantities.get(i);

            Book book = bookMapper.selectById(bookId);
            if (book == null) {
                throw new RuntimeException("商品不存在");
            }

            if (book.getStock() < quantity) {
                throw new RuntimeException("商品" + book.getBookName() + "库存不足");
            }

            // 计算商品总价
            BigDecimal itemTotal = book.getPrice().multiply(BigDecimal.valueOf(quantity));
            totalAmount = totalAmount.add(itemTotal);

            // 创建订单项
            OrderItem orderItem = new OrderItem();
            orderItem.setBookId(book.getBookId());
            orderItem.setBookName(book.getBookName());
            orderItem.setCoverImage(book.getCoverImage());
            orderItem.setPrice(book.getPrice());
            orderItem.setQuantity(quantity);
            orderItem.setTotalPrice(itemTotal);
            orderItems.add(orderItem);
        }

        // 4. 创建订单
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setAddressId(addressId);
//        order.setReceiver(address.getReceiver());
//        order.setPhone(address.getPhone());
//        order.setFullAddress(address.getFullAddress());
        order.setTotalAmount(totalAmount);
        order.setFreight(BigDecimal.ZERO); // 免运费
        order.setPayType(payType);
        order.setOrderStatus(1); // 待付款
        order.setCreateTime(LocalDateTime.now());

        if (!save(order)) {
            throw new RuntimeException("创建订单失败");
        }

        // 5. 保存订单项
        for (OrderItem orderItem : orderItems) {
            orderItem.setOrderId(order.getOrderId());
            orderItemMapper.insert(orderItem);
        }

        // 6. 更新图书库存
        for (int i = 0; i < bookIds.size(); i++) {
            bookService.updateStock(bookIds.get(i), quantities.get(i));
        }

        // 注意：直接购买不需要删除购物车中的商品

        return order.getOrderId();
    }

    @Override
    public List<OrderVO> getOrderList(Integer userId, Integer orderStatus) {
        // 使用QueryWrapper构建查询条件，确保字段名映射正确
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        if (orderStatus != null) {
            queryWrapper.eq("order_status", orderStatus);
        }

        List<Order> orders = orderMapper.selectList(queryWrapper);
        List<OrderVO> orderVOs = new ArrayList<>();

        for (Order order : orders) {
            OrderVO orderVO = convertToOrderVO(order);
            orderVOs.add(orderVO);
        }

        return orderVOs;
    }

    @Override
    public OrderVO getOrderDetail(Integer orderId, Integer userId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            return null;
        }

        return convertToOrderVO(order);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean cancelOrder(Integer orderId, Integer userId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            return false;
        }

        // 只有待付款的订单可以取消
        if (!order.getOrderStatus().equals(1)) {
            return false;
        }

        // 更新订单状态为已取消
        order.setOrderStatus(5); // 已取消
        boolean result = updateById(order);

        // 恢复库存
        if (result) {
            List<OrderItem> orderItems = orderItemMapper.selectList(new QueryWrapper<OrderItem>().eq("order_id", orderId));
            for (OrderItem item : orderItems) {
                bookService.updateStock(item.getBookId(), item.getQuantity());
            }
        }

        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean payOrder(Integer orderId, Integer userId, Map<String, String> payInfo) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            return false;
        }

        // 只有待付款的订单可以支付
        if (!order.getOrderStatus().equals(1)) {
            return false;
        }

        // 模拟支付处理
        // TODO: 集成实际的支付接口
        order.setOrderStatus(2); // 待发货
//        order.setPayTime(new Date());
//        order.setPayInfo(StringUtils.collectionToCommaDelimitedString(payInfo.values()));

        return updateById(order);
    }

    @Override
    public boolean confirmReceipt(Integer orderId, Integer userId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            return false;
        }

        // 只有待收货的订单可以确认收货
        if (!order.getOrderStatus().equals(3)) {
            return false;
        }

        order.setOrderStatus(4); // 已完成
//        order.setConfirmTime(new Date());

        return updateById(order);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean deleteOrder(Integer orderId, Integer userId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            return false;
        }

        // 只有已取消或已完成的订单可以删除
        if (!order.getOrderStatus().equals(4) && !order.getOrderStatus().equals(5)) {
            return false;
        }

        // 删除订单项
        orderItemMapper.delete(new QueryWrapper<OrderItem>().eq("order_id", orderId));

        // 删除订单
        return removeById(orderId);
    }

    @Override
    public List<OrderVO> getAdminOrderList(Map<String, Object> params) {
        // TODO: 实现管理员查询订单的复杂查询逻辑
        // 这里简化处理，实际应该根据params构建动态查询条件
        List<Order> orders = orderMapper.selectList(null);
        List<OrderVO> orderVOs = new ArrayList<>();

        for (Order order : orders) {
            OrderVO orderVO = convertToOrderVO(order);
            orderVOs.add(orderVO);
        }

        return orderVOs;
    }

    @Override
    public boolean updateOrderStatus(Integer orderId, Integer orderStatus) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            return false;
        }

        order.setOrderStatus(orderStatus);
//        order.setUpdateTime(new Date());

        // 如果是发货操作，记录发货时间
        if (orderStatus.equals(3)) {
//            order.setShipTime(new Date());
        }

        return updateById(order);
    }

    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        // 生成格式：时间戳 + 随机数
        return System.currentTimeMillis() + "" + (1000 + (int) (Math.random() * 9000));
    }

    /**
     * 将Order实体转换为OrderVO
     */
    private OrderVO convertToOrderVO(Order order) {
        OrderVO orderVO = new OrderVO();
        orderVO.setOrderId(order.getOrderId());
        orderVO.setOrderNo(order.getOrderNo());
        orderVO.setUserId(order.getUserId());
        orderVO.setAddressId(order.getAddressId());
        
        // 获取地址信息
        if (order.getAddressId() != null) {
            Address address = addressMapper.selectById(order.getAddressId());
            if (address != null) {
                orderVO.setReceiver(address.getReceiver());
                orderVO.setPhone(address.getPhone());
                orderVO.setFullAddress(address.getFullAddress());
            }
        }
        
        orderVO.setTotalAmount(order.getTotalAmount());
        orderVO.setFreight(order.getFreight());
        orderVO.setPayType(order.getPayType());
        orderVO.setOrderStatus(order.getOrderStatus());
        orderVO.setOrderStatusName(getOrderStatusName(order.getOrderStatus()));
        orderVO.setCreateTime(order.getCreateTime());

        // 获取订单项
        List<OrderItem> orderItems = orderItemMapper.selectList(new QueryWrapper<OrderItem>().eq("order_id", order.getOrderId()));
        List<OrderItemVO> orderItemVOs = new ArrayList<>();

        for (OrderItem item : orderItems) {
            OrderItemVO itemVO = new OrderItemVO();
            itemVO.setItemId(item.getItemId());
            itemVO.setOrderId(item.getOrderId());
            itemVO.setBookId(item.getBookId());
            itemVO.setBookName(item.getBookName());
            itemVO.setCoverImage(item.getCoverImage());
            itemVO.setPrice(item.getPrice());
            itemVO.setQuantity(item.getQuantity());
            itemVO.setTotalPrice(item.getTotalPrice());
            orderItemVOs.add(itemVO);
        }

        orderVO.setOrderItems(orderItemVOs);
        return orderVO;
    }

    /**
     * 获取订单状态的中文名称
     */
    private String getOrderStatusName(Integer status) {
        Map<Integer, String> statusMap = new HashMap<>();
        statusMap.put(1, "待付款");
        statusMap.put(2, "待发货");
        statusMap.put(3, "待收货");
        statusMap.put(4, "已完成");
        statusMap.put(5, "已取消");

        return statusMap.getOrDefault(status, "未知状态");
    }
}
