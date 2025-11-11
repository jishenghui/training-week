import request from './request.js';

/**
 * 购物车相关API
 */
const cartAPI = {
  /**
   * 获取购物车列表
   * @returns {Promise}
   */
  getCartList: () => {
    return request.get('/cart/list');
  },

  /**
   * 添加商品到购物车
   * @param {Object} cartData - 购物车数据
   * @param {number} cartData.book_id - 图书ID
   * @param {number} [cartData.quantity=1] - 数量
   * @param {number} [cartData.checked=1] - 是否选中 0-否 1-是
   * @returns {Promise}
   */
  addToCart: (cartData) => {
    return request.post('/cart/add', cartData);
  },

  /**
   * 更新购物车商品数量
   * @param {number} cartId - 购物车ID
   * @param {number} quantity - 新数量
   * @returns {Promise}
   */
  updateQuantity: (cartId, quantity) => {
    return request.put(`/cart/updateQuantity/${cartId}`, { quantity });
  },

  /**
   * 更新购物车商品选中状态
   * @param {number} cartId - 购物车ID
   * @param {number} checked - 选中状态 0-否 1-是
   * @returns {Promise}
   */
  updateChecked: (cartId, checked) => {
    return request.put(`/cart/updateChecked/${cartId}`, { checked });
  },

  /**
   * 全选/取消全选
   * @param {number} checked - 选中状态 0-否 1-是
   * @returns {Promise}
   */
  checkAll: (checked) => {
    return request.put('/cart/checkAll', { checked });
  },

  /**
   * 删除购物车商品
   * @param {number} cartId - 购物车ID
   * @returns {Promise}
   */
  deleteCartItem: (cartId) => {
    return request.delete(`/cart/delete/${cartId}`);
  },

  /**
   * 批量删除购物车商品
   * @param {Array<number>} cartIds - 购物车ID数组
   * @returns {Promise}
   */
  batchDeleteCartItems: (cartIds) => {
    return request.post('/cart/batchDelete', { cartIds });
  },

  /**
   * 清空购物车
   * @returns {Promise}
   */
  clearCart: () => {
    return request.post('/cart/clear');
  },

  /**
   * 获取购物车选中商品
   * @returns {Promise}
   */
  getCheckedItems: () => {
    return request.get('/cart/checked');
  },

  /**
   * 获取购物车商品数量
   * @returns {Promise}
   */
  getCartCount: () => {
    return request.get('/cart/count');
  }
};

export default cartAPI;