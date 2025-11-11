package com.book.booksoop.controller;


import com.book.booksoop.entity.Address;
import com.book.booksoop.service.IAddressService;
import com.book.booksoop.utils.AjaxJson;
import com.book.booksoop.utils.UserContext;
import com.book.booksoop.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * <p>
 * 收货地址表 前端控制器
 * </p>
 *
 * @author 
 * @since 2025-11-10
 */
@RestController
@RequestMapping("/address")
public class AddressController {
    
    @Autowired
    private IAddressService addressService;

    /**
     * 获取用户地址列表
     */
    @GetMapping("/list")
    public AjaxJson getUserAddressList() {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return AjaxJson.getNotLogin();
        }

        return AjaxJson.getSuccessData(addressService.getUserAddressList(currentUser.getUserId()));
    }

    /**
     * 获取默认地址
     */
    @GetMapping("/default")
    public AjaxJson getDefaultAddress() {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return AjaxJson.getNotLogin();
        }

        return AjaxJson.getSuccessData(addressService.getDefaultAddress(currentUser.getUserId()));
    }

    /**
     * 获取地址详情
     */
    @GetMapping("/detail/{addressId}")
    public AjaxJson getAddressById(@PathVariable Integer addressId) {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return AjaxJson.getNotLogin();
        }

        return AjaxJson.getSuccessData(addressService.getAddressById(addressId, currentUser.getUserId()));
    }

    /**
     * 新增地址
     */
    @PostMapping("/add")
    public AjaxJson addAddress(@RequestBody Address address) {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return AjaxJson.getNotLogin();
        }

        // 设置地址所属用户
        address.setUserId(currentUser.getUserId());
        
        boolean result = addressService.addAddress(address);
        return result ? AjaxJson.getSuccess("添加成功") : AjaxJson.getError("添加失败");
    }

    /**
     * 更新地址
     */
    @PutMapping("/update")
    public AjaxJson updateAddress(@RequestBody Address address) {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return AjaxJson.getNotLogin();
        }

        boolean result = addressService.updateAddress(address, currentUser.getUserId());
        return result ? AjaxJson.getSuccess("更新成功") : AjaxJson.getError("更新失败");
    }

    /**
     * 删除地址
     */
    @DeleteMapping("/delete/{addressId}")
    public AjaxJson deleteAddress(@PathVariable Integer addressId) {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return AjaxJson.getNotLogin();
        }

        boolean result = addressService.deleteAddress(addressId, currentUser.getUserId());
        return result ? AjaxJson.getSuccess("删除成功") : AjaxJson.getError("删除失败");
    }

    /**
     * 设置默认地址
     */
    @PutMapping("/setDefault/{addressId}")
    public AjaxJson setDefaultAddress(@PathVariable Integer addressId) {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return AjaxJson.getNotLogin();
        }

        boolean result = addressService.setDefaultAddress(addressId, currentUser.getUserId());
        return result ? AjaxJson.getSuccess("设置成功") : AjaxJson.getError("设置失败");
    }

}
