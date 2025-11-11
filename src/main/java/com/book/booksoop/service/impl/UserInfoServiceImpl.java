package com.book.booksoop.service.impl;

import com.book.booksoop.service.IUserInfoService;
import com.book.booksoop.service.IUserService;
import com.book.booksoop.service.IAddressService;
import com.book.booksoop.service.IOrderService;
import com.book.booksoop.vo.InfoVo;
import com.book.booksoop.vo.UserVO;
import com.book.booksoop.vo.AddressVO;
import com.book.booksoop.vo.OrderVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 用户全量信息服务实现类
 * </p>
 *
 * @author 
 * @since 2025-11-11
 */
@Service
public class UserInfoServiceImpl implements IUserInfoService {

    @Autowired
    private IUserService userService;

    @Autowired
    private IAddressService addressService;

    @Autowired
    private IOrderService orderService;

    @Override
    public InfoVo getUserInfoById(Integer userId) {
        InfoVo infoVo = new InfoVo();
        
        // 获取用户信息
        UserVO user = userService.getUserVOById(userId);
        infoVo.setUser(user);
        
        // 获取用户地址列表
        List<AddressVO> addressList = addressService.getUserAddressList(userId);
        infoVo.setAddressList(addressList);
        
        // 获取用户订单列表（所有状态的订单）
        List<OrderVO> orderList = orderService.getOrderList(userId, null);
        infoVo.setOrderList(orderList);
        
        return infoVo;
    }
}