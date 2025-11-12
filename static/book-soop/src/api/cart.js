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
    return request.put('/cart/update', { cartId, quantity });
  },

  /**
   * 更新购物车商品选中状态
   * @param {number} cartId - 购物车ID
   * @param {number} checked - 选中状态 0-否 1-是
   * @returns {Promise}
   */
  updateChecked: (cartId, checked) => {
    return request.put('/cart/update', { cartId, checked });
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
    // 由于delete方法通常不适合传递复杂数据，这里使用post方法
    return request.post('/cart/batchDelete', { cartIds });
  },

  /**
   * 获取购物车选中商品
   * @returns {Promise}
   */
  getCheckedItems: () => {
    return request.get('/cart/checked');
  },

  /**
   * 清空购物车
   * @returns {Promise}
   */
  clearCart: () => {
    return request.delete('/cart/clear');
  },

  /**
   * 获取购物车商品数量（前端计算）
   * @returns {Promise}
   */
  getCartCount: () => {
    return cartAPI.getCartList().then(response => {
      const count = (response.data || []).reduce((sum, item) => sum + item.quantity, 0);
      return { ...response, data: count };
    });
  },

  /**
   * 根据ID获取购物车项详情
   * @param {Array<number>} cartIds - 购物车ID数组
   * @returns {Promise}
   */
  getCartItemsByIds: (cartIds) => {
    // 使用post方法传递ID数组，包装在requestData对象中
    return request.post('/cart/itemsByIds', { cartIds: cartIds });
  }
};

export default cartAPI;