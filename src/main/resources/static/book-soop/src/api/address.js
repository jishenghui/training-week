import request from './request.js';

/**
 * 收货地址相关API
 */
const addressAPI = {
  /**
   * 获取用户地址列表
   * @returns {Promise}
   */
  getAddressList: () => {
    return request.get('/address/list');
  },

  /**
   * 获取地址详情
   * @param {number} addressId - 地址ID
   * @returns {Promise}
   */
  getAddressDetail: (addressId) => {
    return request.get(`/address/detail/${addressId}`);
  },

  /**
   * 获取默认地址
   * @returns {Promise}
   */
  getDefaultAddress: () => {
    return request.get('/address/default');
  },

  /**
   * 添加地址
   * @param {Object} addressData - 地址数据
   * @param {string} addressData.receiver - 收货人
   * @param {string} addressData.phone - 电话
   * @param {string} addressData.full_address - 完整地址
   * @param {number} [addressData.is_default=0] - 是否默认 0-否 1-是
   * @returns {Promise}
   */
  addAddress: (addressData) => {
    return request.post('/address/add', addressData);
  },

  /**
   * 更新地址
   * @param {number} addressId - 地址ID
   * @param {Object} addressData - 地址数据
   * @returns {Promise}
   */
  updateAddress: (addressId, addressData) => {
    return request.put(`/address/update/${addressId}`, addressData);
  },

  /**
   * 删除地址
   * @param {number} addressId - 地址ID
   * @returns {Promise}
   */
  deleteAddress: (addressId) => {
    return request.delete(`/address/delete/${addressId}`);
  },

  /**
   * 设置默认地址
   * @param {number} addressId - 地址ID
   * @returns {Promise}
   */
  setDefaultAddress: (addressId) => {
    return request.put(`/address/setDefault/${addressId}`);
  },

  /**
   * 批量删除地址
   * @param {Array<number>} addressIds - 地址ID数组
   * @returns {Promise}
   */
  batchDeleteAddresses: (addressIds) => {
    return request.post('/address/batchDelete', { addressIds });
  }
};

export default addressAPI;