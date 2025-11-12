<template>
  <div class="app-container">
    <!-- 导航栏 -->
    <nav class="navbar">
      <div class="navbar-container">
        <div class="logo">
          <router-link to="/">图书商城</router-link>
        </div>
        
        <div class="nav-menu">
          <router-link to="/" class="nav-item">首页</router-link>
          <router-link to="/books" class="nav-item">图书列表</router-link>
          <router-link to="/cart" class="nav-item">购物车</router-link>
          <router-link to="/user" class="nav-item">用户中心</router-link>
        </div>
        
        <div class="nav-user">
          <template v-if="isLoggedIn">
            <div class="user-avatar" :title="username" @click="handleAvatarClick">
              <!-- 显示用户头像图片，如果没有则显示默认文字 -->
              <img v-if="userAvatar" :src="userAvatar" :alt="username" class="avatar-img">
              <span v-else>{{ username.charAt(0).toUpperCase() }}</span>
            </div>
            <button @click="logout" class="btn-logout">退出</button>
          </template>
          <template v-else>
            <router-link to="/login" class="btn-login">登录</router-link>
            <router-link to="/register" class="btn-register">注册</router-link>
          </template>
        </div>
      </div>
    </nav>

    <!-- 主内容区 -->
    <main class="main-content">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>

    <!-- 页脚 -->
    <footer class="footer">
      <div class="footer-container">
        <div class="footer-info">
          <h3>图书商城</h3>
          <p>提供优质的图书资源，让阅读成为一种享受</p>
        </div>
        <div class="footer-links">
          <h4>快速链接</h4>
          <ul>
            <li><router-link to="/">首页</router-link></li>
            <li><router-link to="/books">图书列表</router-link></li>
            <li><router-link to="/user">用户中心</router-link></li>
          </ul>
        </div>
        <div class="footer-contact">
          <h4>联系我们</h4>
          <p>邮箱：support@booksoop.com</p>
          <p>电话：400-123-4567</p>
        </div>
      </div>
      <div class="footer-bottom">
        <p>&copy; {{ new Date().getFullYear() }} 图书商城. 保留所有权利.</p>
      </div>
    </footer>
  </div>
</template>

<script>
import { getAvatarPath } from './utils/image.js';
import userAPI from './api/user.js';

export default {
  name: 'App',
  data() {
    return {
      userInfo: null
    }
  },
  computed: {
    isLoggedIn() {
      // 兼容原有token逻辑和新的Spring Session登录状态
      return !!localStorage.getItem('token') || localStorage.getItem('isLoggedIn') === 'true';
    },
    username() {
      return localStorage.getItem('username') || '用户';
    },
    userAvatar() {
      // 如果有用户信息且有头像，则返回处理后的头像路径
      if (this.userInfo && this.userInfo.avatar) {
        return getAvatarPath(this.userInfo.avatar);
      }
      return null;
    }
  },
  methods: {
    async logout() {
      try {
        // 调用后端登出接口
        await userAPI.logout();
      } catch (error) {
        console.error('登出请求失败:', error);
      } finally {
        // 清除本地登录状态
        localStorage.removeItem('token');
        localStorage.removeItem('username');
        localStorage.removeItem('userInfo');
        localStorage.removeItem('isLoggedIn');
        // 重定向到首页并刷新页面
        this.$router.push('/');
        // 刷新页面以确保所有状态都被清除
        window.location.reload();
      }
    },

    // 修改密码后退出登录
    async logoutAfterPasswordChange() {
      console.log('密码修改成功，正在退出登录...');
      await this.logout();
    },
    
    // 获取用户信息
    loadUserInfo() {
      try {
        const userInfoStr = localStorage.getItem('userInfo');
        if (userInfoStr) {
          this.userInfo = JSON.parse(userInfoStr);
        }
      } catch (error) {
        console.error('解析用户信息失败:', error);
      }
    },
    
    // 处理用户头像点击事件
    handleAvatarClick() {
      // 获取用户信息
      let userInfo = null;
      try {
        const userInfoStr = localStorage.getItem('userInfo');
        if (userInfoStr) {
          userInfo = JSON.parse(userInfoStr);
        }
      } catch (error) {
        console.error('解析用户信息失败:', error);
      }
      
      // 如果用户是管理员(role=1)，则跳转到管理后台
      if (userInfo && userInfo.role === 1) {
        this.$router.push('/admin');
      } else {
        // 普通用户跳转到用户中心
        this.$router.push('/user');
      }
    }
  },
  
  mounted() {
    // 页面加载时获取用户信息
    this.loadUserInfo();
    
    // 监听storage事件，当其他标签页更新localStorage时同步用户信息
    window.addEventListener('storage', (event) => {
      if (event.key === 'userInfo') {
        this.loadUserInfo();
      }
    });
  },
  
  // 监听路由变化，重新加载用户信息
  watch: {
    $route() {
      this.loadUserInfo();
    }
  }
}
</script>

<style>
/* 全局样式重置 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
  color: #333;
  line-height: 1.6;
  background-color: #f5f5f5;
  overflow-y: auto;
}

/* 应用容器 */
.app-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  width: 100%;
  margin: 0;
  box-shadow: 0 0 20px rgba(0, 0, 0, 0.1);
  border-radius: 8px;
}

/* 导航栏样式 */
.navbar {
  background-color: #fff;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  position: sticky;
  top: 0;
  z-index: 1000;
  width: 100%;
}

/* 导航栏容器 */
.navbar-container {
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 60px;
}

.logo {
  font-size: 24px;
  font-weight: bold;
}

.logo a {
  color: #667eea;
  text-decoration: none;
}

.nav-menu {
  display: flex;
  gap: 20px;
}

.nav-item {
  color: #333;
  text-decoration: none;
  padding: 8px 16px;
  border-radius: 4px;
  transition: all 0.3s ease;
}

.nav-item:hover,
.nav-item.router-link-active {
  background-color: #667eea;
  color: white;
}

.nav-user {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-name {
  color: #667eea;
  font-weight: 500;
}

.user-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background-color: #667eea;
  color: white;
  font-size: 16px;
  font-weight: bold;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  overflow: hidden;
}

.user-avatar:hover {
  background-color: #5a67d8;
  transform: scale(1.1);
}

.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.btn-login,
.btn-register,
.btn-logout {
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  text-decoration: none;
  font-size: 14px;
  transition: all 0.3s ease;
}

.btn-login {
  background-color: #f0f0f0;
  color: #333;
}

.btn-register {
  background-color: #667eea;
  color: white;
}

.btn-logout {
  background-color: #ff6b6b;
  color: white;
}

.btn-login:hover,
.btn-register:hover,
.btn-logout:hover {
  opacity: 0.9;
  transform: translateY(-1px);
}

/* 主内容区样式 */
.main-content {
  flex: 1;
  width: 100%;
  padding: 20px;
}

/* 页脚样式 */
.footer {
  background-color: #333;
  color: white;
  padding: 40px 0 20px;
  width: 100%;
}

/* 页脚容器 */
.footer-container {
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  padding: 0 20px;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 30px;
}

.footer-info h3 {
  font-size: 24px;
  margin-bottom: 15px;
  color: #667eea;
}

.footer-links h4,
.footer-contact h4 {
  font-size: 18px;
  margin-bottom: 15px;
  color: #667eea;
}

.footer-links ul {
  list-style: none;
}

.footer-links li {
  margin-bottom: 10px;
}

.footer-links a {
  color: #ccc;
  text-decoration: none;
  transition: color 0.3s ease;
}

.footer-links a:hover {
  color: #667eea;
}

.footer-contact p {
  margin-bottom: 10px;
  color: #ccc;
}

.footer-bottom {
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  text-align: center;
  padding: 20px 20px 0;
  margin-top: 20px;
  border-top: 1px solid #444;
  color: #ccc;
  font-size: 14px;
}
/* 页面切换动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .navbar-container,
  .main-content,
  .footer-container,
  .footer-bottom {
    padding: 0 15px !important;
  }
  
  .navbar-container {
    flex-direction: column;
    height: auto;
    padding: 15px !important;
    gap: 15px;
  }
  
  .main-content {
    padding: 15px !important;
  }
  
  .footer-bottom {
    padding: 20px 15px 0 !important;
  }
  
  .nav-menu {
    flex-wrap: wrap;
    justify-content: center;
    gap: 10px;
  }
  
  .footer-container {
    grid-template-columns: 1fr;
    text-align: center;
  }
}
</style>
