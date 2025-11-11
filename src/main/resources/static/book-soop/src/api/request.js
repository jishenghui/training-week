// 统一请求配置文件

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
    return response.data;
  }

  // 错误处理
  errorHandler(error) {
    console.error('请求错误:', error);
    // 这里可以根据不同的错误状态码进行处理
    if (error.response) {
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
              window.location.href = `/login?redirect=${encodeURIComponent(currentPath)}`;
            }
          }
          break;
        case 403:
          // 禁止访问处理
          console.error('禁止访问');
          break;
        case 404:
          // 资源未找到处理
          console.error('请求的资源不存在');
          break;
        case 500:
          // 服务器错误处理
          console.error('服务器内部错误');
          break;
        default:
          console.error(`请求错误: ${error.response.status}`);
      }
    } else if (error.request) {
      console.error('网络错误，请检查网络连接');
    } else {
      console.error('请求配置错误:', error.message);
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
      // 发送请求
      const response = await fetch(processedConfig.url, {
        method: processedConfig.method || 'GET',
        headers: processedConfig.headers,
        body: processedConfig.method !== 'GET' && processedConfig.method !== 'HEAD' && processedConfig.data 
          ? (processedConfig.contentType === 'application/x-www-form-urlencoded' 
              ? new URLSearchParams(processedConfig.data) 
              : JSON.stringify(processedConfig.data))
          : undefined,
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