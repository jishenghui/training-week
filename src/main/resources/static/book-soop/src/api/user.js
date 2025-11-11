import request from './request.js';

/**
 * 用户相关API
 */
const userAPI = {
  /**
   * 用户登录
   * @param {Object} loginData - 登录数据
   * @param {string} loginData.username - 用户名
   * @param {string} loginData.password - 密码
   * @returns {Promise}
   */
  login: (loginData) => {
    return request.post('/user/login', loginData);
  },

  /**
   * 用户注册
   * @param {Object} registerData - 注册数据
   * @param {string} registerData.username - 用户名
   * @param {string} registerData.password - 密码
   * @param {string} [registerData.nickname] - 昵称
   * @returns {Promise}
   */
  register: (registerData) => {
    return request.post('/user/register', registerData);
  },

  /**
   * 获取用户信息
   * @returns {Promise}
   */
  getUserInfo: () => {
    return request.get('/user/info');
  },

  /**
   * 更新用户信息
   * @param {Object} userData - 用户数据
   * @param {string} [userData.nickname] - 昵称
   * @param {string} [userData.avatar] - 头像地址
   * @returns {Promise}
   */
  updateUserInfo: (userData) => {
    return request.put('/user/update', userData);
  },

  /**
   * 修改密码
   * @param {Object} passwordData - 密码数据
   * @param {string} passwordData.oldPassword - 旧密码
   * @param {string} passwordData.newPassword - 新密码
   * @returns {Promise}
   */
  changePassword: (passwordData) => {
    return request.post('/user/changePassword', passwordData);
  },

  /**
   * 上传头像
   * @param {FormData} formData - 包含头像文件的FormData
   * @returns {Promise}
   */
  uploadAvatar: (formData) => {
    return request.post('/user/uploadAvatar', formData, {
      contentType: 'multipart/form-data'
    });
  },

  /**
   * 用户退出登录
   * @returns {Promise}
   */
  logout: () => {
    return request.post('/user/logout');
  },

  /**
   * 获取用户列表(管理员)
   * @param {Object} params - 查询参数
   * @param {number} params.page - 页码
   * @param {number} params.pageSize - 每页数量
   * @returns {Promise}
   */
  getUserList: (params) => {
    return request.get('/user/list', params);
  },

  /**
   * 更新用户角色(管理员)
   * @param {number} userId - 用户ID
   * @param {Object} roleData - 角色数据
   * @param {number} roleData.role - 角色 0-普通用户 1-管理员
   * @returns {Promise}
   */
  updateUserRole: (userId, roleData) => {
    return request.put(`/user/updateRole/${userId}`, roleData);
  }
};

export default userAPI;