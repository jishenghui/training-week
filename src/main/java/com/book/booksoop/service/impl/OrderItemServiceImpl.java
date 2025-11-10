package com.book.booksoop.service.impl;

import com.book.booksoop.entity.OrderItem;
import com.book.booksoop.mapper.OrderItemMapper;
import com.book.booksoop.service.IOrderItemService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 订单项表 服务实现类
 * </p>
 *
 * @author 
 * @since 2025-11-10
 */
@Service
public class OrderItemServiceImpl extends ServiceImpl<OrderItemMapper, OrderItem> implements IOrderItemService {

}
