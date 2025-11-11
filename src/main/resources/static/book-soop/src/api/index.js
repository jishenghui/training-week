import request from './request.js';
import bookCategoryAPI from './bookCategory.js';
import bookAPI from './book.js';
import userAPI from './user.js';
import addressAPI from './address.js';
import cartAPI from './cart.js';
import orderAPI from './order.js';

/**
 * API 统一出口
 */
const api = {
  // 基础请求方法
  request,
  
  // 分类相关API
  bookCategory: bookCategoryAPI,
  
  // 图书相关API
  book: bookAPI,
  
  // 用户相关API
  user: userAPI,
  
  // 地址相关API
  address: addressAPI,
  
  // 购物车相关API
  cart: cartAPI,
  
  // 订单相关API
  order: orderAPI
};

export default api;

// 也可以单独导出各个模块，方便按需引入
export { request };
export { bookCategoryAPI };
export { bookAPI };
export { userAPI };
export { addressAPI };
export { cartAPI };
export { orderAPI };