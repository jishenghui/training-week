import request from './request.js';

/**
 * 图书相关API
 */
const bookAPI = {
  /**
   * 获取图书列表
   * @returns {Promise}
   */
  getBookList: () => {
    return request.get('/book/list');
  },

  /**
   * 获取图书详情
   * @param {number} bookId - 图书ID
   * @returns {Promise}
   */
  getBookDetail: (bookId) => {
    return request.get(`/book/get/${bookId}`);
  },

  /**
   * 添加图书
   * @param {Object} bookData - 图书数据
   * @returns {Promise}
   */
  addBook: (bookData) => {
    return request.put('/book/add', bookData);
  },

  /**
   * 更新图书
   * @param {Object} bookData - 图书数据
   * @returns {Promise}
   */
  updateBook: (bookData) => {
    return request.put('/book/update', bookData);
  },

  /**
   * 删除图书
   * @param {Object} bookData - 图书数据
   * @returns {Promise}
   */
  deleteBook: (bookData) => {
    return request.delete('/book/delete', bookData);
  },

  /**
   * 根据分类获取图书（调用后端API）
   * @param {number} categoryId - 分类ID
   * @returns {Promise}
   */
  getBooksByCategory: (categoryId) => {
    return request.get('/book/category/' + categoryId);
  },

  /**
   * 搜索图书（调用后端API）
   * @param {string} keyword - 搜索关键词
   * @returns {Promise}
   */
  searchBooks: (keyword) => {
    return request.get('/book/search', { keyword });
  },

  /**
   * 获取推荐图书（调用后端API）
   * @param {number} limit - 获取数量
   * @returns {Promise}
   */
  getRecommendedBooks: (limit = 6) => {
    return request.get('/book/recommended', { limit });
  },

  /**
   * 获取热门图书（调用后端API）
   * @param {number} limit - 获取数量
   * @returns {Promise}
   */
  getHotBooks: (limit = 10) => {
    return request.get('/book/hot', { limit });
  },
  
  /**
   * 上传图书封面
   * @param {FormData} formData - 包含图片文件的表单数据
   * @returns {Promise}
   */
  uploadCover: (formData) => {
    return request.post('/book/upload/cover', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
  }
};

export default bookAPI;