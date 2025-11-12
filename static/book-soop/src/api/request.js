// 统一请求配置文件
import message from '../utils/message.js';

class Request {
  constructor() {
    this.baseURL = '/api'; // 与 vite.config.js 中的代理路径保持一致
    this.timeout = 10000; // 请求超时时间
  }

  // 请求拦截器
  requestInterceptors(config) {
    // 添加 token 等认证信息
    const token = localStorage.getItem('token');
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`;
    }
    return config;
  }

  // 响应拦截器
  responseInterceptors(response) {
    const data = response.data;
    
    // 校验响应code
    if (data.code !== undefined && data.code !== 200) {
      // 如果code不等于200，显示错误信息msg
      const errorMsg = data.msg || '请求失败';
      message.error(errorMsg);
      // 拒绝Promise，让调用方可以在catch中处理
      throw new Error(errorMsg);
    }
    
    return data;
  }

  // 错误处理
  errorHandler(error) {
    console.error('请求错误:', error);
    
    // 如果错误信息已经在responseInterceptors中显示过，则不再重复显示
    if (error.message && error.message !== '请求失败') {
      // 显示自定义错误信息
      if (typeof window !== 'undefined') {
        message.error(error.message);
      }
    } else if (error.response) {
      // 这里可以根据不同的错误状态码进行处理
      switch (error.response.status) {
        case 401:
          // 未授权处理 - 清除token并跳转到登录页
          console.error('未授权访问');
          localStorage.removeItem('token');
          localStorage.removeItem('userInfo');
          // 避免在非浏览器环境下执行
          if (typeof window !== 'undefined' && window.location) {
            const currentPath = window.location.pathname;
            if (currentPath !== '/login') {
              message.error('登录已过期，请重新登录');
              setTimeout(() => {
                window.location.href = `/login?redirect=${encodeURIComponent(currentPath)}`;
              }, 1500);
            }
          }
          break;
        case 403:
          // 禁止访问处理
          console.error('禁止访问');
          if (typeof window !== 'undefined') {
            message.error('没有访问权限');
          }
          break;
        case 404:
          // 资源未找到处理
          console.error('请求的资源不存在');
          if (typeof window !== 'undefined') {
            message.error('请求的资源不存在');
          }
          break;
        case 500:
          // 服务器错误处理
          console.error('服务器内部错误');
          if (typeof window !== 'undefined') {
            message.error('服务器内部错误，请稍后再试');
          }
          break;
        default:
          console.error(`请求错误: ${error.response.status}`);
          if (typeof window !== 'undefined') {
            message.error(`请求错误: ${error.response.status}`);
          }
      }
    } else if (error.request) {
      console.error('网络错误，请检查网络连接');
      if (typeof window !== 'undefined') {
        message.error('网络错误，请检查网络连接');
      }
    } else {
      console.error('请求配置错误:', error.message);
      if (typeof window !== 'undefined' && error.message) {
        message.error(error.message);
      }
    }
    return Promise.reject(error);
  }

  // 核心请求方法
  async request(config) {
    const finalConfig = {
      ...config,
      url: `${this.baseURL}${config.url}`,
      timeout: config.timeout || this.timeout,
      headers: {
        'Content-Type': config.contentType || 'application/json',
        ...config.headers
      },
      withCredentials: true, // 允许携带 cookie
    };

    // 请求拦截器
    const processedConfig = this.requestInterceptors(finalConfig);

    try {
      // 准备请求体
      let body;
      if (processedConfig.method !== 'GET' && processedConfig.method !== 'HEAD' && processedConfig.data) {
        // 如果是FormData类型，直接使用，不设置Content-Type，让浏览器自动设置
        if (processedConfig.data instanceof FormData) {
          body = processedConfig.data;
          // 删除Content-Type头，让浏览器自动设置正确的boundary
          delete processedConfig.headers['Content-Type'];
        } else if (processedConfig.contentType === 'application/x-www-form-urlencoded') {
          body = new URLSearchParams(processedConfig.data);
        } else {
          // 默认JSON格式
          body = JSON.stringify(processedConfig.data);
        }
      }

      // 发送请求
      const response = await fetch(processedConfig.url, {
        method: processedConfig.method || 'GET',
        headers: processedConfig.headers,
        body: body,
        credentials: 'include', // 允许跨域携带 cookie
      });

      // 检查响应状态
      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }

      // 解析响应数据
      const data = await response.json();

      // 响应拦截器
      return this.responseInterceptors({ data, response });
    } catch (error) {
      return this.errorHandler(error);
    }
  }

  // GET 请求
  get(url, params = {}, config = {}) {
    // 构建查询字符串
    const queryString = Object.keys(params).length > 0 
      ? '?' + new URLSearchParams(params).toString()
      : '';
    
    return this.request({
      ...config,
      method: 'GET',
      url: `${url}${queryString}`
    });
  }

  // POST 请求
  post(url, data = {}, config = {}) {
    return this.request({
      ...config,
      method: 'POST',
      url,
      data
    });
  }

  // PUT 请求
  put(url, data = {}, config = {}) {
    return this.request({
      ...config,
      method: 'PUT',
      url,
      data
    });
  }

  // DELETE 请求
  delete(url, params = {}, config = {}) {
    // 构建查询字符串
    const queryString = Object.keys(params).length > 0 
      ? '?' + new URLSearchParams(params).toString()
      : '';
    
    return this.request({
      ...config,
      method: 'DELETE',
      url: `${url}${queryString}`
    });
  }

  // PATCH 请求
  patch(url, data = {}, config = {}) {
    return this.request({
      ...config,
      method: 'PATCH',
      url,
      data
    });
  }

  // HEAD 请求
  head(url, config = {}) {
    return this.request({
      ...config,
      method: 'HEAD',
      url
    });
  }
}

// 创建实例并导出
const request = new Request();
export default request;