<template>
  <div class="login-page">
    <div class="login-container">
      <h1>用户登录</h1>
      <form class="login-form" @submit.prevent="handleLogin">
        <div class="form-group">
          <label for="username">用户名</label>
          <input 
            type="text" 
            id="username" 
            v-model="loginForm.username"
            placeholder="请输入用户名"
            required
          />
        </div>
        <div class="form-group">
          <label for="password">密码</label>
          <input 
            type="password" 
            id="password" 
            v-model="loginForm.password"
            placeholder="请输入密码"
            required
          />
        </div>
        <div class="form-options">
          <div class="remember-me">
            <input type="checkbox" id="remember" v-model="loginForm.remember">
            <label for="remember">记住我</label>
          </div>
          <a href="#" class="forgot-password">忘记密码？</a>
        </div>
        <button type="submit" class="btn-login" :disabled="loading">
          {{ loading ? '登录中...' : '登录' }}
        </button>
        <div class="register-link">
          还没有账号？<router-link to="/register">立即注册</router-link>
        </div>
      </form>
    </div>
  </div>
</template>

<script>
import api from '../api/index.js';

export default {
  name: 'Login',
  data() {
    return {
      loginForm: {
        username: '',
        password: '',
        remember: false
      },
      loading: false
    }
  },
  methods: {
    async handleLogin() {
      try {
        this.loading = true;
        console.log('登录信息:', this.loginForm);
        
        // 使用API进行登录
        const response = await api.user.login({
          username: this.loginForm.username,
          password: this.loginForm.password
        });
        
        // 根据后端返回的code判断登录是否成功
        if (response.code === 200 || response.code === 0) {
          // 登录成功后存储数据 - 兼容Spring Session，不依赖token
          if (response.data) {
            localStorage.setItem('userInfo', JSON.stringify(response.data));
            localStorage.setItem('username', response.data.username || this.loginForm.username);
          } else {
            localStorage.setItem('username', this.loginForm.username);
          }
          
          // 设置登录状态标记（Spring Session会自动设置cookie）
          localStorage.setItem('isLoggedIn', 'true');
          
          // 如果勾选了记住我，可以存储到 localStorage
          if (this.loginForm.remember) {
            localStorage.setItem('rememberedUsername', this.loginForm.username);
          } else {
            localStorage.removeItem('rememberedUsername');
          }
          
          // 先显示成功提示
          alert('登录成功！');
          
          // 获取登录前的重定向地址，如果没有则跳转到首页
          const redirect = this.$route.query.redirect || '/';
          this.$router.push(redirect);
          
          // 刷新页面以确保所有状态都被正确更新
          window.location.reload();
        } else {
          // 登录失败，显示错误信息
          console.error('登录失败:', response);
          alert(response.msg || '登录失败，请检查用户名和密码');
        }
      } catch (error) {
        console.error('登录请求错误:', error);
        // 显示错误信息
        if (error.response?.data?.msg) {
          alert(error.response.data.msg);
        } else if (error.message) {
          alert(error.message);
        } else {
          alert('登录失败，请检查网络连接或稍后再试');
        }
      } finally {
        this.loading = false;
      }
    },
    checkRememberedUser() {
      // 检查是否有记住的用户名
      const rememberedUsername = localStorage.getItem('rememberedUsername');
      if (rememberedUsername) {
        this.loginForm.username = rememberedUsername;
        this.loginForm.remember = true;
      }
    }
  },
  mounted() {
    // 检查是否已登录，如果已登录则跳转到首页（兼容原有token逻辑和新的Spring Session）
    const isLoggedIn = localStorage.getItem('token') || localStorage.getItem('isLoggedIn') === 'true';
    if (isLoggedIn) {
      this.$router.push('/');
    } else {
      this.checkRememberedUser();
    }
  }
}
</script>

<style scoped>
.login-page {
  min-height: calc(100vh - 120px); /* 减去导航栏和页脚的高度 */
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.login-container {
  background-color: white;
  padding: 40px;
  border-radius: 8px;
  box-shadow: 0 5px 20px rgba(0,0,0,0.1);
  width: 100%;
  max-width: 400px;
}

.login-container h1 {
  text-align: center;
  color: #333;
  margin-bottom: 30px;
  font-size: 28px;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-group label {
  font-weight: 500;
  color: #333;
  font-size: 14px;
}

.form-group input {
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 16px;
  transition: border-color 0.3s ease;
}

.form-group input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.2);
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.remember-me {
  display: flex;
  align-items: center;
  gap: 8px;
}

.remember-me label {
  font-weight: normal;
  color: #666;
  cursor: pointer;
  font-size: 14px;
}

.forgot-password {
  color: #667eea;
  text-decoration: none;
  font-size: 14px;
  transition: color 0.3s ease;
}

.forgot-password:hover {
  color: #5a67d8;
  text-decoration: underline;
}

.btn-login {
  padding: 12px;
  background-color: #667eea;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 16px;
  font-weight: bold;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.btn-login:hover {
  background-color: #5a67d8;
}

.register-link {
  text-align: center;
  color: #666;
  font-size: 14px;
}

.register-link a {
  color: #667eea;
  text-decoration: none;
  font-weight: 500;
  transition: color 0.3s ease;
}

.register-link a:hover {
  color: #5a67d8;
  text-decoration: underline;
}

/* 响应式设计 */
@media (max-width: 480px) {
  .login-container {
    padding: 25px;
  }
  
  .login-container h1 {
    font-size: 24px;
    margin-bottom: 25px;
  }
  
  .form-group input {
    font-size: 14px;
  }
}
</style>