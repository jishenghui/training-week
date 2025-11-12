<template>
  <div class="register-page">
    <div class="register-container">
      <h1>用户注册</h1>
      <form class="register-form" @submit.prevent="handleRegister">
        <div class="form-group">
          <label for="username">用户名</label>
          <input 
            type="text" 
            id="username" 
            v-model="registerForm.username"
            placeholder="请输入用户名（3-20个字符）"
            required
            minlength="3"
            maxlength="20"
          />
        </div>
        <div class="form-group">
          <label for="email">邮箱</label>
          <input 
            type="email" 
            id="email" 
            v-model="registerForm.email"
            placeholder="请输入邮箱"
            required
          />
        </div>
        <div class="form-group">
          <label for="password">密码</label>
          <input 
            type="password" 
            id="password" 
            v-model="registerForm.password"
            placeholder="请输入密码（至少6位）"
            required
            minlength="6"
          />
          <p class="password-hint" v-if="!isPasswordValid">
            密码至少需要6位字符
          </p>
        </div>
        <div class="form-group">
          <label for="confirmPassword">确认密码</label>
          <input 
            type="password" 
            id="confirmPassword" 
            v-model="registerForm.confirmPassword"
            placeholder="请再次输入密码"
            required
          />
          <p class="password-hint" v-if="passwordsNotMatch">
            两次输入的密码不一致
          </p>
        </div>
        <div class="form-group">
          <div class="form-agree">
            <input type="checkbox" id="agree" v-model="registerForm.agree" required>
            <label for="agree">
              我已阅读并同意 <a href="#" target="_blank">用户协议</a> 和 <a href="#" target="_blank">隐私政策</a>
            </label>
          </div>
        </div>
        <button type="submit" class="btn-register" :disabled="!isFormValid">注册</button>
        <div class="login-link">
          已有账号？<router-link to="/login">立即登录</router-link>
        </div>
      </form>
    </div>
  </div>
</template>

<script>
import api from '../api/index.js';

export default {
  name: 'Register',
  data() {
    return {
      registerForm: {
        username: '',
        email: '',
        password: '',
        confirmPassword: '',
        agree: false
      }
    }
  },
  computed: {
    isPasswordValid() {
      return this.registerForm.password.length >= 6;
    },
    passwordsNotMatch() {
      return this.registerForm.password !== this.registerForm.confirmPassword && this.registerForm.confirmPassword;
    },
    isFormValid() {
      return this.registerForm.username && 
             this.registerForm.email && 
             this.isPasswordValid && 
             !this.passwordsNotMatch && 
             this.registerForm.agree;
    }
  },
  methods: {
    async handleRegister() {
      try {
        console.log('注册信息:', this.registerForm);
        
        // 准备注册数据，移除确认密码字段
        const registerData = {
          username: this.registerForm.username,
          email: this.registerForm.email,
          password: this.registerForm.password
        };
        
        // 调用后端注册API
        const response = await api.user.register(registerData);
        
        // 根据后端返回的code判断注册是否成功
        if (response.code === 200 || response.code === 0) {
          alert('注册成功！请登录');
          // 注册成功后跳转到登录页
          this.$router.push('/login');
        } else {
          // 显示后端返回的错误信息
          alert(response.message || '注册失败，请重试');
        }
      } catch (error) {
        console.error('注册请求失败:', error);
        alert('网络错误，请稍后重试');
      }
    }
  },
  mounted() {
    // 检查是否已登录，如果已登录则跳转到首页（与路由守卫保持一致）
    const isLoggedIn = localStorage.getItem('bookUser') || localStorage.getItem('isLoggedIn') === 'true';
    if (isLoggedIn) {
      this.$router.push('/');
    }
  }
}
</script>

<style scoped>
.register-page {
  min-height: calc(100vh - 120px); /* 减去导航栏和页脚的高度 */
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.register-container {
  background-color: white;
  padding: 40px;
  border-radius: 8px;
  box-shadow: 0 5px 20px rgba(0,0,0,0.1);
  width: 100%;
  max-width: 450px;
}

.register-container h1 {
  text-align: center;
  color: #333;
  margin-bottom: 30px;
  font-size: 28px;
}

.register-form {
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

.password-hint {
  color: #ff6b6b;
  font-size: 12px;
  margin: 4px 0 0 0;
}

.form-agree {
  display: flex;
  align-items: flex-start;
  gap: 8px;
}

.form-agree input[type="checkbox"] {
  margin-top: 4px;
}

.form-agree label {
  font-weight: normal;
  color: #666;
  font-size: 14px;
  flex: 1;
}

.form-agree a {
  color: #667eea;
  text-decoration: none;
}

.form-agree a:hover {
  text-decoration: underline;
}

.btn-register {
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

.btn-register:hover:not(:disabled) {
  background-color: #5a67d8;
}

.btn-register:disabled {
  background-color: #ccc;
  cursor: not-allowed;
}

.login-link {
  text-align: center;
  color: #666;
  font-size: 14px;
}

.login-link a {
  color: #667eea;
  text-decoration: none;
  font-weight: 500;
  transition: color 0.3s ease;
}

.login-link a:hover {
  color: #5a67d8;
  text-decoration: underline;
}

/* 响应式设计 */
@media (max-width: 480px) {
  .register-container {
    padding: 25px;
  }
  
  .register-container h1 {
    font-size: 24px;
    margin-bottom: 25px;
  }
  
  .form-group input {
    font-size: 14px;
  }
}
</style>