package com.book.booksoop.service.impl;

import com.book.booksoop.entity.Address;
import com.book.booksoop.mapper.AddressMapper;
import com.book.booksoop.service.IAddressService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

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

}
