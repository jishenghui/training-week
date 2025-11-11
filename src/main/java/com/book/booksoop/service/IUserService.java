package com.book.booksoop.service;

import com.book.booksoop.entity.User;
import com.book.booksoop.vo.UserVO;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 用户表 服务类
 * </p>
 *
 * @author 
 * @since 2025-11-10
 */
public interface IUserService extends IService<User> {

    /**
     * 用户登录
     */
    UserVO login(String username, String password);
    
    /**
     * 用户注册
     */
    boolean register(User user);
    
    /**
     * 根据用户名获取用户信息
     */
    User getUserByUsername(String username);
    
    /**
     * 根据用户ID获取用户VO信息
     */
    UserVO getUserVOById(Integer userId);
    
    /**
     * 更新用户信息
     */
    boolean updateUserInfo(User user);

    boolean updatePassword(Integer userId, String oldPassword, String newPassword);
}
