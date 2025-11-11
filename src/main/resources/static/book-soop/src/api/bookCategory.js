import request from './request.js';

/**
 * 图书分类相关API
 */
const bookCategoryAPI = {
  /**
   * 获取所有分类列表
   * @returns {Promise}
   */
  getCategoryList: () => {
    return request.get('/bookCategory/list');
  },

  /**
   * 获取分类详情
   * @param {number} categoryId - 分类ID
   * @returns {Promise}
   */
  getCategoryDetail: (categoryId) => {
    return request.get(`/bookCategory/detail/${categoryId}`);
  },

  /**
   * 获取顶级分类
   * @returns {Promise}
   */
  getTopCategories: () => {
    return request.get('/bookCategory/top');
  },

  /**
   * 获取子分类
   * @param {number} parentId - 父分类ID
   * @returns {Promise}
   */
  getChildCategories: (parentId) => {
    return request.get('/bookCategory/child', { parentId });
  },

  /**
   * 添加分类
   * @param {Object} categoryData - 分类数据
   * @param {string} categoryData.categoryName - 分类名称
   * @param {number} categoryData.parentId - 父分类ID(0为顶级)
   * @returns {Promise}
   */
  addCategory: (categoryData) => {
    return request.post('/bookCategory/add', categoryData);
  },

  /**
   * 更新分类
   * @param {number} categoryId - 分类ID
   * @param {Object} categoryData - 分类数据
   * @param {string} categoryData.categoryName - 分类名称
   * @param {number} categoryData.parentId - 父分类ID
   * @returns {Promise}
   */
  updateCategory: (categoryId, categoryData) => {
    return request.put(`/bookCategory/update/${categoryId}`, categoryData);
  },

  /**
   * 删除分类
   * @param {number} categoryId - 分类ID
   * @returns {Promise}
   */
  deleteCategory: (categoryId) => {
    return request.delete(`/bookCategory/delete/${categoryId}`);
  }
};

export default bookCategoryAPI;