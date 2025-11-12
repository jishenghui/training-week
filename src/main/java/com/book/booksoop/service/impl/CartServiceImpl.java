package com.book.booksoop.service.impl;

import com.book.booksoop.entity.Book;
import com.book.booksoop.entity.Cart;
import com.book.booksoop.mapper.BookMapper;
import com.book.booksoop.mapper.CartMapper;
import com.book.booksoop.service.ICartService;
import com.book.booksoop.vo.CartVO;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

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

    @Autowired
    private BookMapper bookMapper;

    @Override
    public List<CartVO> getCartList(Integer userId) {
        QueryWrapper<Cart> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        List<Cart> carts = this.list(wrapper);
        return convertToCartVOList(carts);
    }

    @Override
    public boolean addToCart(Integer userId, Integer bookId, Integer quantity) {
        // 检查商品是否存在
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            return false;
        }

        // 检查购物车中是否已存在该商品
        QueryWrapper<Cart> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId).eq("book_id", bookId);
        Cart existingCart = this.getOne(wrapper);

        if (existingCart != null) {
            // 如果已存在，增加数量
            existingCart.setQuantity(existingCart.getQuantity() + quantity);
            return this.updateById(existingCart);
        } else {
            // 如果不存在，创建新的购物车项
            Cart newCart = new Cart();
            newCart.setUserId(userId);
            newCart.setBookId(bookId);
            newCart.setQuantity(quantity);
            newCart.setChecked(1); // 默认选中
            return this.save(newCart);
        }
    }

    @Override
    public boolean updateCartQuantity(Integer cartId, Integer quantity) {
        Cart cart = this.getById(cartId);
        if (cart != null) {
            cart.setQuantity(quantity);
            return this.updateById(cart);
        }
        return false;
    }

    @Override
    public boolean updateCartChecked(Integer cartId, Integer checked) {
        Cart cart = this.getById(cartId);
        if (cart != null) {
            cart.setChecked(checked);
            return this.updateById(cart);
        }
        return false;
    }

    @Override
    public boolean deleteCartItem(Integer cartId, Integer userId) {
        // 确保只能删除自己的购物车商品
        QueryWrapper<Cart> wrapper = new QueryWrapper<>();
        wrapper.eq("cart_id", cartId).eq("user_id", userId);
        return this.remove(wrapper);
    }

    @Override
    public boolean batchDeleteCartItems(List<Integer> cartIds, Integer userId) {
        if (cartIds == null || cartIds.isEmpty()) {
            return false;
        }
        // 确保只能删除自己的购物车商品
        QueryWrapper<Cart> wrapper = new QueryWrapper<>();
        wrapper.in("cart_id", cartIds).eq("user_id", userId);
        return this.remove(wrapper);
    }

    @Override
    public List<CartVO> getCheckedCartItems(Integer userId) {
        QueryWrapper<Cart> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId).eq("checked", 1);
        List<Cart> carts = this.list(wrapper);
        return convertToCartVOList(carts);
    }

    @Override
    public boolean clearCart(Integer userId) {
        QueryWrapper<Cart> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        return this.remove(wrapper);
    }

    @Override
    public List<CartVO> getCartItemsByIds(List<Integer> cartIds) {
        if (cartIds == null || cartIds.isEmpty()) {
            return new ArrayList<>();
        }
        
        QueryWrapper<Cart> wrapper = new QueryWrapper<>();
        wrapper.in("cart_id", cartIds);
        List<Cart> carts = this.list(wrapper);
        return convertToCartVOList(carts);
    }

    // 辅助方法：将Cart实体转换为CartVO
    private CartVO convertToCartVO(Cart cart) {
        CartVO cartVO = new CartVO();
        cartVO.setCartId(cart.getCartId());
        cartVO.setUserId(cart.getUserId());
        cartVO.setBookId(cart.getBookId());
        cartVO.setQuantity(cart.getQuantity());
        cartVO.setChecked(cart.getChecked());

        // 获取图书信息
        Book book = bookMapper.selectById(cart.getBookId());
        if (book != null) {
            cartVO.setBookName(book.getBookName());
            cartVO.setCoverImage(book.getCoverImage());
            cartVO.setPrice(book.getPrice());
        }

        return cartVO;
    }

    // 辅助方法：批量转换
    private List<CartVO> convertToCartVOList(List<Cart> carts) {
        List<CartVO> cartVOList = new ArrayList<>();
        for (Cart cart : carts) {
            cartVOList.add(convertToCartVO(cart));
        }
        return cartVOList;
    }
}


