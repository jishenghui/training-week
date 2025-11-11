package com.book.booksoop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.book.booksoop.entity.User;
import com.book.booksoop.mapper.UserMapper;
import com.book.booksoop.service.IUserService;
import com.book.booksoop.vo.UserVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 用户表 服务实现类
 * </p>
 *
 * @author
 * @since 2025-11-10
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Override
    public UserVO login(String username, String password) {
        // 根据用户名查询用户
        User user = getUserByUsername(username);
        if (user != null) {
            // 验证密码（由于SQL中密码是明文存储，这里直接比较）
            // 实际项目中应该使用加密存储和验证
            if (password.equals(user.getPassword())) {
                return convertToUserVO(user);
            }
        }
        return null;
    }

    @Override
    public boolean register(User user) {
        // 检查用户名是否已存在
        if (getUserByUsername(user.getUsername()) != null) {
            return false;
        }
        // 设置默认角色为普通用户
        user.setRole(0);
        // 保存用户
        return this.save(user);
    }

    @Override
    public User getUserByUsername(String username) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", username);
        return this.getOne(wrapper);
    }

    @Override
    public UserVO getUserVOById(Integer userId) {
        User user = this.getById(userId);
        if (user != null) {
            return convertToUserVO(user);
        }
        return null;
    }

    @Override
    public boolean updateUserInfo(User user) {
        // 不允许更新密码，密码需要单独修改
        User existingUser = this.getById(user.getUserId());
        if (existingUser != null) {
            // 保留原密码
            user.setPassword(existingUser.getPassword());
            return this.updateById(user);
        }
        return false;
    }

    @Override
    public boolean updatePassword(Integer userId, String oldPassword, String newPassword) {
        boolean equals = this.getById(userId).getPassword().equals(oldPassword);
        if (equals) {
            User user = new User();
            user.setUserId(userId);
            user.setPassword(newPassword);
            return this.updateById(user);

        } else {
            return false;
        }
    }


// 辅助方法：将User实体转换为UserVO
private UserVO convertToUserVO(User user) {
    UserVO userVO = new UserVO();
    BeanUtils.copyProperties(user, userVO);
    // 转换字段名，数据库中是userId，VO中也是userId，不需要额外转换
    return userVO;
}
}
