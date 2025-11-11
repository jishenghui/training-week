import request from './request.js';

/**
 * 图书相关API
 */
const bookAPI = {
  /**
   * 获取图书列表
   * @param {Object} params - 查询参数
   * @param {number} params.page - 页码
   * @param {number} params.pageSize - 每页数量
   * @param {number} [params.categoryId] - 分类ID
   * @param {string} [params.keyword] - 搜索关键词
   * @returns {Promise}
   */
  getBookList: (params) => {
    return request.get('/book/list', params);
  },

  /**
   * 获取图书详情
   * @param {number} bookId - 图书ID
   * @returns {Promise}
   */
  getBookDetail: (bookId) => {
    return request.get(`/book/detail/${bookId}`);
  },

  /**
   * 根据分类获取图书
   * @param {number} categoryId - 分类ID
   * @param {Object} params - 分页参数
   * @returns {Promise}
   */
  getBooksByCategory: (categoryId, params) => {
    return request.get(`/book/category/${categoryId}`, params);
  },

  /**
   * 添加图书
   * @param {Object} bookData - 图书数据
   * @param {string} bookData.bookName - 图书名称
   * @param {number} bookData.categoryId - 所属分类
   * @param {string} bookData.author - 作者
   * @param {string} [bookData.publisher] - 出版社
   * @param {number} bookData.price - 售价
   * @param {number} bookData.stock - 库存
   * @param {string} [bookData.coverImage] - 封面图片
   * @param {string} [bookData.description] - 图书描述
   * @returns {Promise}
   */
  addBook: (bookData) => {
    return request.post('/book/add', bookData);
  },

  /**
   * 更新图书
   * @param {number} bookId - 图书ID
   * @param {Object} bookData - 图书数据
   * @returns {Promise}
   */
  updateBook: (bookId, bookData) => {
    return request.put(`/book/update/${bookId}`, bookData);
  },

  /**
   * 删除图书
   * @param {number} bookId - 图书ID
   * @returns {Promise}
   */
  deleteBook: (bookId) => {
    return request.delete(`/book/delete/${bookId}`);
  },

  /**
   * 批量删除图书
   * @param {Array<number>} bookIds - 图书ID数组
   * @returns {Promise}
   */
  batchDeleteBooks: (bookIds) => {
    return request.post('/book/batchDelete', { bookIds });
  },

  /**
   * 搜索图书
   * @param {string} keyword - 搜索关键词
   * @param {Object} params - 分页参数
   * @returns {Promise}
   */
  searchBooks: (keyword, params) => {
    return request.get('/book/search', { keyword, ...params });
  },

  /**
   * 获取推荐图书
   * @param {number} limit - 获取数量
   * @returns {Promise}
   */
  getRecommendedBooks: (limit = 10) => {
    return request.get('/book/recommended', { limit });
  },

  /**
   * 获取热门图书
   * @param {number} limit - 获取数量
   * @returns {Promise}
   */
  getHotBooks: (limit = 10) => {
    return request.get('/book/hot', { limit });
  }
};

export default bookAPI;