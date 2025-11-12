package com.book.booksoop.service;

import com.book.booksoop.entity.Cart;
import com.book.booksoop.vo.CartVO;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * <p>
 * 购物车表 服务类
 * </p>
 *
 * @author 
 * @since 2025-11-10
 */
public interface ICartService extends IService<Cart> {

    /**
     * 获取用户的购物车列表
     */
    List<CartVO> getCartList(Integer userId);
    
    /**
     * 添加商品到购物车
     */
    boolean addToCart(Integer userId, Integer bookId, Integer quantity);
    
    /**
     * 更新购物车商品数量
     */
    boolean updateCartQuantity(Integer cartId, Integer quantity);
    
    /**
     * 更新购物车商品选中状态
     */
    boolean updateCartChecked(Integer cartId, Integer checked);
    
    /**
     * 删除购物车商品
     */
    boolean deleteCartItem(Integer cartId, Integer userId);
    
    /**
     * 批量删除购物车商品
     */
    boolean batchDeleteCartItems(List<Integer> cartIds, Integer userId);
    
    /**
     * 获取用户选中的购物车商品
     */
    List<CartVO> getCheckedCartItems(Integer userId);
    
    /**
     * 清空用户购物车
     */
    boolean clearCart(Integer userId);
    
    /**
     * 根据购物车ID列表获取购物车项
     * @param cartIds 购物车ID列表
     * @return 购物车项列表
     */
    List<CartVO> getCartItemsByIds(List<Integer> cartIds);
}
