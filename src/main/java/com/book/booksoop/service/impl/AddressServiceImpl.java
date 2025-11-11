package com.book.booksoop.service.impl;

import com.book.booksoop.entity.Address;
import com.book.booksoop.mapper.AddressMapper;
import com.book.booksoop.service.IAddressService;
import com.book.booksoop.vo.AddressVO;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * <p>
 * 收货地址表 服务实现类
 * </p>
 *
 * @author 
 * @since 2025-11-10
 */
@Service
public class AddressServiceImpl extends ServiceImpl<AddressMapper, Address> implements IAddressService {

    @Autowired
    private AddressMapper addressMapper;

    @Override
    public List<AddressVO> getUserAddressList(Integer userId) {
        QueryWrapper<Address> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).orderByDesc("is_default").orderByDesc("update_time");
        
        List<Address> addresses = addressMapper.selectList(queryWrapper);
        List<AddressVO> addressVOs = new ArrayList<>();
        
        for (Address address : addresses) {
            addressVOs.add(convertToAddressVO(address));
        }
        
        return addressVOs;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean setDefaultAddress(Integer addressId, Integer userId) {
        // 1. 验证地址是否存在且属于当前用户
        Address address = addressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            return false;
        }
        
        // 2. 先将该用户所有地址设为非默认
        QueryWrapper<Address> updateWrapper = new QueryWrapper<>();
        updateWrapper.eq("user_id", userId);
        addressMapper.update(new Address().setUserId(0), updateWrapper);
        
        // 3. 设置指定地址为默认
        address.setIsDefault(1);
        return addressMapper.updateById(address) > 0;
    }

    @Override
    public AddressVO getAddressById(Integer addressId, Integer userId) {
        QueryWrapper<Address> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", addressId).eq("user_id", userId);
        
        Address address = addressMapper.selectOne(queryWrapper);
        return address != null ? convertToAddressVO(address) : null;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean addAddress(Address address) {
        // 检查是否是用户的第一个地址，如果是则设为默认地址
        QueryWrapper<Address> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", address.getUserId());
        Long count = addressMapper.selectCount(queryWrapper);
        
        if (count == 0 || address.getIsDefault() == 1) {
            // 如果是默认地址，先将其他地址设为非默认
            if (address.getIsDefault() == 1) {
                QueryWrapper<Address> updateWrapper = new QueryWrapper<>();
                updateWrapper.eq("user_id", address.getUserId());
                addressMapper.update(new Address().setIsDefault(0), updateWrapper);
            } else {
                // 第一个地址默认设为默认地址
                address.setIsDefault(1);
            }
        }
        
        return addressMapper.insert(address) > 0;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean updateAddress(Address address, Integer userId) {
        // 验证地址是否存在且属于当前用户
        QueryWrapper<Address> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", address.getUserId()).eq("user_id", userId);
        Address oldAddress = addressMapper.selectOne(queryWrapper);
        
        if (oldAddress == null) {
            return false;
        }
        
        // 如果要设为默认地址，先将其他地址设为非默认
        if (address.getIsDefault() == 1) {
            QueryWrapper<Address> updateWrapper = new QueryWrapper<>();
            updateWrapper.eq("user_id", userId);
            addressMapper.update(new Address().setAddressId(0), updateWrapper);
        }
        
        // 确保user_id不被修改
        address.setUserId(userId);
        
        return addressMapper.updateById(address) > 0;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean deleteAddress(Integer addressId, Integer userId) {
        // 验证地址是否存在且属于当前用户
        QueryWrapper<Address> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", addressId).eq("user_id", userId);
        Address address = addressMapper.selectOne(queryWrapper);
        
        if (address == null) {
            return false;
        }
        
        // 删除地址
        boolean result = addressMapper.deleteById(addressId) > 0;
        
        // 如果删除的是默认地址，则将用户的第一个地址设为默认地址
        if (result && address.getIsDefault() == 1) {
            QueryWrapper<Address> defaultWrapper = new QueryWrapper<>();
            defaultWrapper.eq("user_id", userId).orderByDesc("create_time");
            Address firstAddress = addressMapper.selectOne(defaultWrapper);
            
            if (firstAddress != null) {
                firstAddress.setIsDefault(1);
                addressMapper.updateById(firstAddress);
            }
        }
        
        return result;
    }

    @Override
    public AddressVO getDefaultAddress(Integer userId) {
        QueryWrapper<Address> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).eq("is_default", 1);
        
        Address address = addressMapper.selectOne(queryWrapper);
        return address != null ? convertToAddressVO(address) : null;
    }

    /**
     * 将Address实体转换为AddressVO
     */
    private AddressVO convertToAddressVO(Address address) {
        AddressVO addressVO = new AddressVO();
        addressVO.setAddressId(address.getAddressId());
        addressVO.setUserId(address.getUserId());
        addressVO.setReceiver(address.getReceiver());
        addressVO.setPhone(address.getPhone());
        addressVO.setFullAddress(address.getFullAddress());
        addressVO.setIsDefault(address.getIsDefault());
        return addressVO;
    }
}
