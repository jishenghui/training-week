package com.book.booksoop.controller;


import com.book.booksoop.entity.User;
import com.book.booksoop.service.IUserInfoService;
import com.book.booksoop.service.IUserService;
import com.book.booksoop.utils.AjaxJson;
import com.book.booksoop.utils.ImageUploadUtil;
import com.book.booksoop.utils.UserContext;
import com.book.booksoop.vo.InfoVo;
import com.book.booksoop.vo.UserVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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

    @Autowired
    private IUserInfoService userInfoService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public AjaxJson login(@RequestBody Map<String, String> loginData, HttpServletRequest request) {
        String username = loginData.get("username");
        String password = loginData.get("password");

        if (username == null || password == null) {
            return AjaxJson.getError("用户名或密码不能为空");
        }

        UserVO userVO = userService.login(username, password);
        if (userVO != null) {
            // 在实际项目中，这里应该生成token并返回
            UserContext.setCurrentUser(userVO);

            // 将用户信息设置到HttpSession中，确保Spring Session能正确工作
            HttpSession session = request.getSession();
            session.setAttribute("bookUser", userVO);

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
     * 更新用户密码
     * @param passwordData
     * @return
     */
    @PostMapping("/update/password")
    public AjaxJson updatePassword(@RequestBody Map<String, String> passwordData) {
        String oldPassword = passwordData.get("oldPassword");
        String newPassword = passwordData.get("newPassword");

        if (oldPassword == null || newPassword == null) {
            return AjaxJson.getError("旧密码或新密码不能为空");
        }

        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser != null) {
            boolean result = userService.updatePassword(currentUser.getUserId(), oldPassword, newPassword);
            if (result) {
                return AjaxJson.getSuccess("密码修改成功");
            } else {
                return AjaxJson.getError("旧密码错误");
            }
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
    public AjaxJson logout(HttpServletRequest request) {
        UserContext.clearCurrentUser();

        // 清除HttpSession中的用户信息
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute("bookUser");
            session.invalidate();
        }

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

    /**
     * 获取用户的完整信息（包括用户信息、地址列表、订单列表）
     */
    @GetMapping("/full-info")
    public AjaxJson getUserFullInfo() {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser != null) {
            InfoVo infoVo = userInfoService.getUserInfoById(currentUser.getUserId());
            return AjaxJson.getSuccessData(infoVo);
        } else {
            return AjaxJson.getNotLogin();
        }
    }

    /**
     * 上传用户头像
     * @param file 头像文件
     * @return
     */
    @PostMapping(value = "/upload/avatar", consumes = "multipart/form-data")
    public AjaxJson uploadAvatar(@RequestParam(value = "file", required = false) MultipartFile file) {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return AjaxJson.getNotLogin();
        }

        // 检查文件是否存在
        if (file == null || file.isEmpty()) {
            return AjaxJson.getError("上传文件不能为空，请确保选择了有效的文件");
        }

        try {
            // 上传头像并获取保存的文件名
            String fileName = ImageUploadUtil.uploadImage(file, "images/");
            
            // 更新用户头像信息
            User user = new User();
            user.setUserId(currentUser.getUserId());
            user.setAvatar(fileName);
            boolean result = userService.updateUserInfo(user);
            
            if (result) {
                // 更新成功后刷新上下文
                UserVO updatedUser = userService.getUserVOById(currentUser.getUserId());
                UserContext.setCurrentUser(updatedUser);
                return AjaxJson.getSuccessData(fileName);
            } else {
                return AjaxJson.getError("头像更新失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return AjaxJson.getError("头像上传失败: " + e.getMessage());
        }
    }

}