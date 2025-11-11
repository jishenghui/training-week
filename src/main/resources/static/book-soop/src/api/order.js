import request from './request.js';

/**
 * 订单相关API
 */
const orderAPI = {
  /**
   * 获取订单列表
   * @param {Object} params - 查询参数
   * @param {number} params.page - 页码
   * @param {number} params.pageSize - 每页数量
   * @param {number} [params.orderStatus] - 订单状态
   * @returns {Promise}
   */
  getOrderList: (params) => {
    return request.get('/order/list', params);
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
   * 根据订单号获取订单
   * @param {string} orderNo - 订单编号
   * @returns {Promise}
   */
  getOrderByNo: (orderNo) => {
    return request.get('/order/byNo', { orderNo });
  },

  /**
   * 创建订单
   * @param {Object} orderData - 订单数据
   * @param {number} orderData.address_id - 地址ID
   * @param {number} orderData.pay_type - 支付方式 1-微信 2-支付宝
   * @param {Array<number>} [orderData.cartIds] - 购物车ID数组
   * @returns {Promise}
   */
  createOrder: (orderData) => {
    return request.post('/order/create', orderData);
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
   * @param {number} payData.pay_type - 支付方式
   * @returns {Promise}
   */
  payOrder: (orderId, payData) => {
    return request.post(`/order/pay/${orderId}`, payData);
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
    return request.post('/order/batchDelete', { orderIds });
  },

  /**
   * 获取订单统计
   * @returns {Promise}
   */
  getOrderStatistics: () => {
    return request.get('/order/statistics');
  },

  /**
   * 获取订单项
   * @param {number} orderId - 订单ID
   * @returns {Promise}
   */
  getOrderItems: (orderId) => {
    return request.get(`/order/items/${orderId}`);
  },

  /**
   * 管理员发货
   * @param {number} orderId - 订单ID
   * @param {Object} shipData - 物流信息
   * @returns {Promise}
   */
  shipOrder: (orderId, shipData) => {
    return request.put(`/order/ship/${orderId}`, shipData);
  },

  /**
   * 获取所有订单列表(管理员)
   * @param {Object} params - 查询参数
   * @returns {Promise}
   */
  getAllOrders: (params) => {
    return request.get('/order/allList', params);
  }
};

export default orderAPI;