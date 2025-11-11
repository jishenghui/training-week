package com.book.booksoop.controller;


import com.book.booksoop.entity.User;
import com.book.booksoop.service.IUserService;
import com.book.booksoop.utils.AjaxJson;
import com.book.booksoop.utils.UserContext;
import com.book.booksoop.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * <p>
 * 用户表 前端控制器
 * </p>
 *
 * @author 
 * @since 2025-11-10
 */
@RestController
@RequestMapping("/user")
public class UserController {
    
    @Autowired
    private IUserService userService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public AjaxJson login(@RequestBody Map<String, String> loginData) {
        String username = loginData.get("username");
        String password = loginData.get("password");
        
        if (username == null || password == null) {
            return AjaxJson.getError("用户名或密码不能为空");
        }
        
        UserVO userVO = userService.login(username, password);
        if (userVO != null) {
            // 在实际项目中，这里应该生成token并返回
            UserContext.setCurrentUser(userVO);
            return AjaxJson.getSuccessData(userVO);
        } else {
            return AjaxJson.getError("用户名或密码错误");
        }
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public AjaxJson register(@RequestBody User user) {
        if (user.getUsername() == null || user.getPassword() == null) {
            return AjaxJson.getError("用户名或密码不能为空");
        }
        
        boolean result = userService.register(user);
        if (result) {
            return AjaxJson.getSuccess("注册成功");
        } else {
            return AjaxJson.getError("用户名已存在");
        }
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/info")
    public AjaxJson getCurrentUserInfo() {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser != null) {
            return AjaxJson.getSuccessData(currentUser);
        } else {
            return AjaxJson.getNotLogin();
        }
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/update")
    public AjaxJson updateUserInfo(@RequestBody User user) {
        boolean result = userService.updateUserInfo(user);
        if (result) {
            // 更新成功后刷新上下文
            UserVO updatedUser = userService.getUserVOById(user.getUserId());
            UserContext.setCurrentUser(updatedUser);
            return AjaxJson.getSuccess("更新成功");
        } else {
            return AjaxJson.getError("更新失败");
        }
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public AjaxJson logout() {
        UserContext.clearCurrentUser();
        return AjaxJson.getSuccess("登出成功");
    }

    /**
     * 管理员获取用户列表
     */
    @GetMapping("/list")
    public AjaxJson list() {
        return AjaxJson.getSuccessData(userService.list());
    }

    /**
     * 根据ID获取用户信息
     */
    @GetMapping("/get/{id}")
    public AjaxJson getById(@PathVariable Integer id) {
        return AjaxJson.getSuccessData(userService.getUserVOById(id));
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/delete/{id}")
    public AjaxJson delete(@PathVariable Integer id) {
        boolean result = userService.removeById(id);
        return result ? AjaxJson.getSuccess("删除成功") : AjaxJson.getError("删除失败");
    }

}