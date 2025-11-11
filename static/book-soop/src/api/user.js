import request from './request.js';

/**
 * 用户相关API
 */
const userAPI = {
  /**
   * 获取用户列表
   * @returns {Promise}
   */
  getUserList: () => {
    return request.get('/user/list');
  },

  /**
   * 添加用户（注册功能）
   * @param {Object} userData - 用户数据
   * @returns {Promise}
   */
  addUser: (userData) => {
    return request.put('/user/add', userData);
  },

  /**
   * 删除用户
   * @param {Object} userData - 用户数据
   * @returns {Promise}
   */
  deleteUser: (userData) => {
    return request.delete('/user/delete', userData);
  },

  /**
   * 更新用户信息
   * @param {Object} userData - 用户数据
   * @returns {Promise}
   */
  updateUser: (userData) => {
    return request.put('/user/update', userData);
  },

  /**
   * 根据ID获取用户信息
   * @param {number} id - 用户ID
   * @returns {Promise}
   */
  getUserById: (id) => {
    return request.get('/user/get', { id });
  },

  /**
   * 用户登录（调用后端API）
   * @param {Object} loginData - 登录数据
   * @returns {Promise}
   */
  login: (loginData) => {
    return request.post('/user/login', loginData).then(response => {
      // 根据后端返回的code判断登录是否成功
      if (response.code === 200 || response.code === 0) {
        // 登录成功，存储用户信息和token
        if (response.token) {
          localStorage.setItem('token', response.token);
        }
        if (response.data) {
          localStorage.setItem('userInfo', JSON.stringify(response.data));
          localStorage.setItem('username', response.data.username);
        }
      }
      return response;
    });
  },

  /**
   * 用户注册（调用后端API）
   * @param {Object} registerData - 注册数据
   * @returns {Promise}
   */
  register: (registerData) => {
    return request.post('/user/register', registerData);
  },

  /**
   * 获取当前用户信息（调用后端API）
   * @returns {Promise}
   */
  getUserInfo: () => {
    return request.get('/user/current');
  },

  /**
   * 退出登录（调用后端API）
   * @returns {Promise}
   */
  logout: () => {
    return request.post('/user/logout').then(response => {
      // 清除本地存储
      localStorage.removeItem('token');
      localStorage.removeItem('userInfo');
      localStorage.removeItem('username');
      return response;
    });
  }
};

export default userAPI;