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
    return request.get('/order');
  },

  /**
   * 获取订单详情
   * @param {number} orderId - 订单ID
   * @returns {Promise}
   */
  getOrderDetail: (orderId) => {
    return request.get(`/order/${orderId}`);
  },

  /**
   * 创建订单
   * @param {Object} orderData - 订单数据（包含addressId, cartIds, payType）
   * @returns {Promise}
   */
  createOrder: (orderData) => {
    const { addressId, cartIds, payType } = orderData;
    return request.post('/order', { addressId, cartIds, payType });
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
    return request.delete(`/order/${orderId}`);
  },

  /**
   * 批量删除订单
   * @param {Array<number>} orderIds - 订单ID数组
   * @returns {Promise}
   */
  batchDeleteOrders: (orderIds) => {
    return request.post('/order/batch-delete', { orderIds });
  }
};

export default orderAPI;