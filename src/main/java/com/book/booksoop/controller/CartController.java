package com.book.booksoop.controller;


import com.book.booksoop.entity.Cart;
import com.book.booksoop.service.ICartService;
import com.book.booksoop.utils.AjaxJson;
import com.book.booksoop.utils.UserContext;
import com.book.booksoop.vo.CartVO;
import com.book.booksoop.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 购物车表 前端控制器
 * </p>
 *
 * @author 
 * @since 2025-11-10
 */
@RestController
@RequestMapping("/cart")
public class CartController {
    
    @Autowired
    private ICartService cartService;

    /**
     * 获取当前用户的购物车列表
     */
    @GetMapping("/list")
    public AjaxJson getCartList() {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return AjaxJson.getNotLogin();
        }
        return AjaxJson.getSuccessData(cartService.getCartList(currentUser.getUserId()));
    }

    /**
     * 根据购物车ID数组获取购物车项
     * @param requestData 请求数据，包含cartIds字段
     * @return 购物车项列表
     */
    @PostMapping("/itemsByIds")
    public AjaxJson getCartItemsByIds(@RequestBody Map<String, List<Integer>> requestData) {
        List<Integer> cartIds = requestData.get("cartIds");
        if (cartIds == null || cartIds.isEmpty()) {
            return AjaxJson.getSuccessData(new ArrayList<>());
        }

        List<CartVO> cartItems = cartService.getCartItemsByIds(cartIds);
        return AjaxJson.getSuccessData(cartItems);
    }

    /**
     * 添加商品到购物车
     */
    @PostMapping("/add")
    public AjaxJson addToCart(@RequestBody Map<String, Integer> requestData) {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return AjaxJson.getNotLogin();
        }

        Integer bookId = requestData.get("bookId");
        Integer quantity = requestData.getOrDefault("quantity", 1);

        if (bookId == null || quantity <= 0) {
            return AjaxJson.getError("参数错误");
        }

        boolean result = cartService.addToCart(currentUser.getUserId(), bookId, quantity);
        return result ? AjaxJson.getSuccess("添加成功") : AjaxJson.getError("添加失败");
    }

    /**
     * 更新购物车商品
     */
    @PutMapping("/update")
    public AjaxJson updateCart(@RequestBody Map<String, Object> requestData) {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return AjaxJson.getNotLogin();
        }

        Integer cartId = (Integer) requestData.get("cartId");
        if (cartId == null) {
            return AjaxJson.getError("参数错误");
        }

        boolean result;
        if (requestData.containsKey("quantity")) {
            // 更新数量
            Integer quantity = (Integer) requestData.get("quantity");
            result = cartService.updateCartQuantity(cartId, quantity);
        } else if (requestData.containsKey("checked")) {
            // 更新选中状态
            Integer checked = (Integer) requestData.get("checked");
            result = cartService.updateCartChecked(cartId, checked);
        } else {
            return AjaxJson.getError("参数错误");
        }

        return result ? AjaxJson.getSuccess("更新成功") : AjaxJson.getError("更新失败");
    }

    /**
     * 删除购物车商品
     */
    @DeleteMapping("/delete/{cartId}")
    public AjaxJson deleteCartItem(@PathVariable Integer cartId) {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return AjaxJson.getNotLogin();
        }

        boolean result = cartService.deleteCartItem(cartId, currentUser.getUserId());
        return result ? AjaxJson.getSuccess("删除成功") : AjaxJson.getError("删除失败");
    }

    /**
     * 批量删除购物车商品
     */
    @DeleteMapping("/batchDelete")
    public AjaxJson batchDeleteCartItems(@RequestBody Map<String, List<Integer>> requestData) {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return AjaxJson.getNotLogin();
        }

        List<Integer> cartIds = requestData.get("cartIds");
        if (cartIds == null || cartIds.isEmpty()) {
            return AjaxJson.getError("参数错误");
        }

        boolean result = cartService.batchDeleteCartItems(cartIds, currentUser.getUserId());
        return result ? AjaxJson.getSuccess("删除成功") : AjaxJson.getError("删除失败");
    }

    /**
     * 获取选中的购物车商品
     */
    @GetMapping("/checked")
    public AjaxJson getCheckedCartItems() {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return AjaxJson.getNotLogin();
        }

        return AjaxJson.getSuccessData(cartService.getCheckedCartItems(currentUser.getUserId()));
    }

    /**
     * 清空购物车
     */
    @DeleteMapping("/clear")
    public AjaxJson clearCart() {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return AjaxJson.getNotLogin();
        }

        boolean result = cartService.clearCart(currentUser.getUserId());
        return result ? AjaxJson.getSuccess("清空成功") : AjaxJson.getError("清空失败");
    }

}