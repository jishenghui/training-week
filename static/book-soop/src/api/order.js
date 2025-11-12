import request from './request.js';

/**
 * 订单相关API
 */
const orderAPI = {
  /**
   * 获取订单列表
   * @returns {Promise}
   */
  getOrderList: () => {
    return request.get('/order/list');
  },

  /**
   * 获取订单详情
   * @param {number} orderId - 订单ID
   * @returns {Promise}
   */
  getOrderDetail: (orderId) => {
    return request.get(`/order/detail/${orderId}`);
  },

  /**
   * 创建订单
   * @param {Object} orderData - 订单数据（包含addressId, payType，以及cartIds或items）
   * @returns {Promise}
   */
  createOrder: (orderData) => {
    const { addressId, cartIds, items, payType } = orderData;
    // 根据传入的数据决定使用哪种方式创建订单
    if (items && items.length > 0) {
      // 直接购买
      return request.post('/order', { addressId, items, payType });
    } else if (cartIds && cartIds.length > 0) {
      // 购物车购买
      return request.post('/order', { addressId, cartIds, payType });
    } else {
      // 参数错误
      return Promise.reject(new Error('参数错误'));
    }
  },

  /**
   * 取消订单
   * @param {number} orderId - 订单ID
   * @returns {Promise}
   */
  cancelOrder: (orderId) => {
    return request.put(`/order/cancel/${orderId}`);
  },

  /**
   * 支付订单
   * @param {number} orderId - 订单ID
   * @param {Object} payData - 支付数据
   * @returns {Promise}
   */
  payOrder: (orderId, payData) => {
    return request.put(`/order/pay/${orderId}`, payData);
  },

  /**
   * 确认收货
   * @param {number} orderId - 订单ID
   * @returns {Promise}
   */
  confirmReceipt: (orderId) => {
    return request.put(`/order/confirm/${orderId}`);
  },

  /**
   * 删除订单
   * @param {number} orderId - 订单ID
   * @returns {Promise}
   */
  deleteOrder: (orderId) => {
    return request.delete(`/order/delete/${orderId}`);
  },

  /**
   * 批量删除订单
   * @param {Array<number>} orderIds - 订单ID数组
   * @returns {Promise}
   */
  batchDeleteOrders: (orderIds) => {
    return request.post('/order/batch-delete', { orderIds });
  },

  /**
   * 管理员：获取所有订单列表
   * @returns {Promise}
   */
  getAdminOrderList: () => {
    return request.get('/order/admin/list');
  },

  /**
   * 管理员：更新订单状态
   * @param {number} orderId - 订单ID
   * @param {number} orderStatus - 新的订单状态
   * @returns {Promise}
   */
  updateOrderStatus: (orderId, orderStatus) => {
    return request.put(`/order/admin/updateStatus/${orderId}`, { orderStatus });
  }
};

export default orderAPI;