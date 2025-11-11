<template>
  <div class="user-center">
    <h1>用户中心</h1>
    <div class="user-container">
      <div class="user-sidebar">
        <div class="user-info">
          <div class="avatar">{{ username.charAt(0).toUpperCase() }}</div>
          <h3>{{ username }}</h3>
          <p class="user-level">普通会员</p>
        </div>
        <nav class="user-nav">
          <ul>
            <li <router-link to="/user" exact class="nav-item">
              <span class="nav-icon">👤</span>
              <span>个人信息</span>
            </li>
            <li <router-link to="/orders" class="nav-item">
              <span class="nav-icon">📋</span>
              <span>我的订单</span>
            </li>
            <li <router-link to="/user/address" class="nav-item">
              <span class="nav-icon">📍</span>
              <span>收货地址</span>
            </li>
            <li <router-link to="/user/favorites" class="nav-item">
              <span class="nav-icon">❤️</span>
              <span>我的收藏</span>
            </li>
            <li <router-link to="/user/settings" class="nav-item">
              <span class="nav-icon">⚙️</span>
              <span>账户设置</span>
            </li>
          </ul>
        </nav>
      </div>
      <div class="user-main">
        <div v-if="activeTab === 'profile'">
          <div class="section">
            <h2>个人信息</h2>
            <form class="profile-form">
              <div class="form-group">
                <label>用户名：</label>
                <input type="text" v-model="userForm.username" disabled>
              </div>
              <div class="form-group">
                <label>邮箱：</label>
                <input type="email" v-model="userForm.email">
              </div>
              <div class="form-group">
                <label>手机号：</label>
                <input type="tel" v-model="userForm.phone">
              </div>
              <div class="form-group">
                <label>性别：</label>
                <div class="radio-group">
                  <input type="radio" id="male" name="gender" v-model="userForm.gender" value="male">
                  <label for="male">男</label>
                  <input type="radio" id="female" name="gender" v-model="userForm.gender" value="female">
                  <label for="female">女</label>
                </div>
              </div>
              <div class="form-group">
                <label>生日：</label>
                <input type="date" v-model="userForm.birthday">
              </div>
              <button type="button" @click="updateProfile" class="btn-update">保存修改</button>
            </form>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'UserCenter',
  data() {
    return {
      username: localStorage.getItem('username') || '用户',
      activeTab: 'profile',
      userForm: {
        username: localStorage.getItem('username') || '用户',
        email: '',
        phone: '',
        gender: 'male',
        birthday: ''
      }
    }
  },
  methods: {
    updateProfile() {
      // 保存个人信息
      alert('个人信息已更新');
    },
    loadUserInfo() {
      // 这里将来会从 API 获取用户信息
    }
  },
  mounted() {
    this.loadUserInfo();
    // 检查是否登录，如果没有登录则重定向到登录页
    if (!localStorage.getItem('token')) {
      this.$router.push('/login');
    }
  }
}
</script>

<style scoped>
.user-center {
  padding: 20px;
}

h1 {
  color: #333;
  margin-bottom: 30px;
}

.user-container {
  display: flex;
  gap: 30px;
  background-color: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.user-sidebar {
  width: 260px;
  background-color: #f8f9fa;
  padding: 20px;
}

.user-info {
  text-align: center;
  padding: 20px 0;
  border-bottom: 1px solid #e0e0e0;
  margin-bottom: 20px;
}

.avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background-color: #667eea;
  color: white;
  font-size: 32px;
  font-weight: bold;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 15px;
}

.user-info h3 {
  margin: 0 0 5px 0;
  color: #333;
}

.user-level {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.user-nav ul {
  list-style: none;
  padding: 0;
}

.user-nav li {
  margin-bottom: 5px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 12px 16px;
  color: #333;
  text-decoration: none;
  border-radius: 4px;
  transition: all 0.3s ease;
}

.nav-item:hover,
.nav-item.router-link-active {
  background-color: #667eea;
  color: white;
}

.nav-icon {
  font-size: 20px;
}

.user-main {
  flex: 1;
  padding: 30px;
}

.section h2 {
  color: #333;
  margin-bottom: 20px;
  font-size: 20px;
}

.profile-form {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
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
}

.form-group input {
  padding: 10px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 16px;
}

.form-group input:disabled {
  background-color: #f5f5f5;
  cursor: not-allowed;
}

.radio-group {
  display: flex;
  gap: 20px;
  align-items: center;
}

.radio-group label {
  font-weight: normal;
  cursor: pointer;
}

.btn-update {
  grid-column: 1 / -1;
  padding: 12px;
  background-color: #667eea;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 16px;
  font-weight: bold;
  cursor: pointer;
  transition: background-color 0.3s ease;
  max-width: 200px;
}

.btn-update:hover {
  background-color: #5a67d8;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .user-container {
    flex-direction: column;
  }
  
  .user-sidebar {
    width: 100%;
  }
  
  .profile-form {
    grid-template-columns: 1fr;
  }
  
  .btn-update {
    max-width: 100%;
  }
}
</style>