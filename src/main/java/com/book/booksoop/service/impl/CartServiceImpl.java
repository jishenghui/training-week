package com.book.booksoop.service.impl;

import com.book.booksoop.entity.Cart;
import com.book.booksoop.mapper.CartMapper;
import com.book.booksoop.service.ICartService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 购物车表 服务实现类
 * </p>
 *
 * @author 
 * @since 2025-11-10
 */
@Service
public class CartServiceImpl extends ServiceImpl<CartMapper, Cart> implements ICartService {

}
