package com.book.booksoop.service;

import com.book.booksoop.entity.Address;
import com.baomidou.mybatisplus.extension.service.IService;
import com.book.booksoop.vo.AddressVO;

import java.util.List;

/**
 * <p>
 * 收货地址表 服务类
 * </p>
 *
 * @author 
 * @since 2025-11-10
 */
public interface IAddressService extends IService<Address> {

    /**
     * 获取用户的地址列表
     * @param userId 用户ID
     * @return 地址列表
     */
    List<AddressVO> getUserAddressList(Integer userId);

    /**
     * 设置默认地址
     * @param addressId 地址ID
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean setDefaultAddress(Integer addressId, Integer userId);

    /**
     * 根据ID获取地址
     * @param addressId 地址ID
     * @param userId 用户ID
     * @return 地址信息
     */
    AddressVO getAddressById(Integer addressId, Integer userId);

    /**
     * 新增地址
     * @param address 地址信息
     * @return 是否成功
     */
    boolean addAddress(Address address);

    /**
     * 更新地址
     * @param address 地址信息
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean updateAddress(Address address, Integer userId);

    /**
     * 删除地址
     * @param addressId 地址ID
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean deleteAddress(Integer addressId, Integer userId);

    /**
     * 获取用户的默认地址
     * @param userId 用户ID
     * @return 默认地址
     */
    AddressVO getDefaultAddress(Integer userId);
}
