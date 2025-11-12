<template>
  <div class="user-center">
    <h1>用户中心</h1>
    <div class="user-container">
      <div class="user-sidebar">
        <div class="user-info">
            <div class="avatar">
              <img v-if="userInfo.avatar" :src="getAvatarPath(userInfo.avatar)" :alt="userInfo.username" class="avatar-img">
              <span v-else>{{ userInfo.username ? userInfo.username.charAt(0).toUpperCase() : 'U' }}</span>
            </div>
            <h3>{{ userInfo.username || '用户' }}</h3>
            <p class="user-level">{{ userInfo.role === 1 ? '管理员' : '普通会员' }}</p>
          </div>
        <nav class="user-nav">
          <ul>
            <li>
              <a href="javascript:void(0)" @click="setActiveTab('profile')" class="nav-item" :class="{ 'router-link-active': activeTab === 'profile' }">
                <span class="nav-icon">👤</span>
                <span>个人信息</span>
              </a>
            </li>
            <li>
              <a href="javascript:void(0)" @click="setActiveTab('orders')" class="nav-item" :class="{ 'router-link-active': activeTab === 'orders' }">
                <span class="nav-icon">📋</span>
                <span>我的订单</span>
              </a>
            </li>
            <li>
              <a href="javascript:void(0)" @click="setActiveTab('addresses')" class="nav-item" :class="{ 'router-link-active': activeTab === 'addresses' }">
                <span class="nav-icon">📍</span>
                <span>收货地址</span>
              </a>
            </li>
            <li>
              <a href="javascript:void(0)" @click="setActiveTab('settings')" class="nav-item" :class="{ 'router-link-active': activeTab === 'settings' }">
                <span class="nav-icon">⚙️</span>
                <span>账户设置</span>
              </a>
            </li>
          </ul>
        </nav>
      </div>
      <div class="user-main">
        <!-- 个人信息 -->
        <div v-if="activeTab === 'profile'" class="tab-content">
          <div class="section">
            <h2>基本信息</h2>
            <div class="profile-info">
              <div class="info-item">
                <span class="label">用户名：</span>
                <span class="value">{{ userInfo.username || '-' }}</span>
              </div>
              <div class="info-item">
                <span class="label">昵称：</span>
                <span class="value">{{ userInfo.nickname || '-' }}</span>
              </div>
              <div class="info-item">
                <span class="label">用户角色：</span>
                <span class="value">{{ userInfo.role === 1 ? '管理员' : '普通用户' }}</span>
              </div>
              <div class="info-item">
                <span class="label">注册时间：</span>
                <span class="value">{{ userInfo.createTime || '-' }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 订单信息 -->
        <div v-if="activeTab === 'orders'" class="tab-content">
          <div class="section">
            <h2>我的订单</h2>
            <div v-if="orders.length === 0" class="empty-orders">
              暂无订单
            </div>
            <div v-else class="orders-list">
              <div v-for="order in orders" :key="order.orderId" class="order-card">
                <div class="order-header">
                  <div class="order-no">订单号：{{ order.orderNo }}</div>
                  <div class="order-status" :class="'status-' + order.orderStatus">
                    {{ getOrderStatusText(order.orderStatus) }}
                  </div>
                </div>
                <div class="order-items">
                  <div v-for="item in order.orderItems" :key="item.itemId" class="order-item">
                    <img :src="getBookCoverPath(item.coverImage)" :alt="item.bookName" class="item-image">
                    <div class="item-details">
                      <div class="item-name">{{ item.bookName }}</div>
                      <div class="item-price">¥{{ item.price }}</div>
                      <div class="item-quantity">数量：{{ item.quantity }}</div>
                    </div>
                  </div>
                </div>
                <div class="order-footer">
                  <div class="order-total">总计：¥{{ order.totalAmount }}</div>
                  <div class="order-time">{{ order.createTime }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 地址信息 -->
        <div v-if="activeTab === 'addresses'" class="tab-content">
          <div class="section">
            <div class="section-header">
              <h2>收货地址</h2>
              <button @click="openAddAddressDialog" class="btn-add-address">添加地址</button>
            </div>
            <div v-if="addresses.length === 0" class="empty-addresses">
              暂无收货地址
            </div>
            <div v-else class="addresses-list">
              <div v-for="address in addresses" :key="address.addressId" class="address-card">
                <div class="address-header">
                  <div class="receiver">{{ address.receiver }}</div>
                  <div v-if="address.isDefault === 1" class="default-tag">默认</div>
                </div>
                <div class="address-details">
                  <div class="phone">{{ address.phone }}</div>
                  <div class="address">{{ address.fullAddress }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 添加地址对话框 -->
        <div v-if="dialogVisible" class="dialog-overlay" @click="closeDialog">
          <div class="dialog" @click.stop>
            <div class="dialog-header">
              <h3>添加收货地址</h3>
              <button class="dialog-close" @click="closeDialog">×</button>
            </div>
            <div class="dialog-body">
              <form class="address-form">
                <div class="form-group">
                  <label>收货人：</label>
                  <input type="text" v-model="addressForm.receiver" placeholder="请输入收货人姓名">
                </div>
                <div class="form-group">
                  <label>电话：</label>
                  <input type="text" v-model="addressForm.phone" placeholder="请输入联系电话">
                </div>
                <div class="form-group">
                  <label>完整地址：</label>
                  <input type="text" v-model="addressForm.fullAddress" placeholder="请输入完整地址（包括省市区和详细地址）">
                </div>
                <div class="form-group checkbox-group">
                  <label>
                    <input type="checkbox" v-model="addressForm.isDefault" :true-value="1" :false-value="0">
                    设为默认地址
                  </label>
                </div>
              </form>
            </div>
            <div class="dialog-footer">
              <button @click="closeDialog" class="btn-cancel">取消</button>
              <button @click="addAddress" class="btn-confirm">确定</button>
            </div>
          </div>
        </div>

        <!-- 账户设置 -->
        <div v-if="activeTab === 'settings'" class="tab-content">
          <div class="section">
            <h2>账户设置</h2>
            <div class="settings-tabs">
              <button 
                :class="['tab-button', { active: settingsTab === 'profile' }]" 
                @click="settingsTab = 'profile'"
              >
                基本信息
              </button>
              <button 
                :class="['tab-button', { active: settingsTab === 'password' }]" 
                @click="settingsTab = 'password'"
              >
                修改密码
              </button>
            </div>
            
            <!-- 基本信息设置 -->
            <div v-show="settingsTab === 'profile'" class="settings-content">
              <form class="profile-form">
                <div class="form-group">
                  <label>用户名：</label>
                  <input type="text" v-model="editForm.username" disabled>
                </div>
                <div class="form-group">
                  <label>昵称：</label>
                  <input type="text" v-model="editForm.nickname">
                </div>
                <div class="form-group">
                  <label>头像：</label>
                  <div class="avatar-upload">
                    <div class="current-avatar">
                      <img v-if="avatarPreview" :src="avatarPreview" :alt="editForm.username" class="avatar-preview">
                      <img v-else-if="editForm.avatar" :src="getAvatarPath(editForm.avatar)" :alt="editForm.username" class="avatar-preview">
                      <div v-else class="avatar-placeholder">暂无头像</div>
                    </div>
                    <input type="file" ref="avatarInput" @change="handleAvatarChange" accept="image/*" class="file-input">
                    <button type="button" @click="$refs.avatarInput.click()" class="btn-upload">选择图片</button>
                    <button type="button" @click="uploadAvatar" class="btn-save" :disabled="!selectedFile">上传头像</button>
                  </div>
                </div>
                <button type="button" @click="updateProfile" class="btn-update">保存修改</button>
              </form>
            </div>
            
            <!-- 密码修改 -->
            <div v-show="settingsTab === 'password'" class="settings-content">
              <form class="password-form">
                <div class="form-group">
                  <label>旧密码：</label>
                  <input type="password" v-model="passwordForm.oldPassword" placeholder="请输入旧密码">
                </div>
                <div class="form-group">
                  <label>新密码：</label>
                  <input type="password" v-model="passwordForm.newPassword" placeholder="请输入新密码">
                </div>
                <div class="form-group">
                  <label>确认新密码：</label>
                  <input type="password" v-model="passwordForm.confirmPassword" placeholder="请再次输入新密码">
                </div>
                <button type="button" @click="updatePassword" class="btn-update">修改密码</button>
              </form>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import userAPI from '../api/user.js';
import addressAPI from '../api/address.js';
import { getAvatarPath, getBookCoverPath } from '../utils/image.js';

export default {
  name: 'UserCenter',
  data() {
    return {
      activeTab: 'profile',
      settingsTab: 'profile', // 账户设置子标签页
      userInfo: {
        userId: null,
        username: '',
        nickname: '',
        avatar: '',
        role: 0,
        createTime: ''
      },
      orders: [],
      addresses: [],
      editForm: {
        userId: null,
        username: '',
        nickname: '',
        avatar: ''
      },
      passwordForm: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      selectedFile: null, // 选中的头像文件
      avatarPreview: '', // 头像预览数据
      // 地址对话框相关数据
      dialogVisible: false,
      addressForm: {
        receiver: '',
        phone: '',
        fullAddress: '',
        isDefault: 0
      }
    }
  },
  methods: {
    // 处理头像路径
    getAvatarPath(avatarPath) {
      return getAvatarPath(avatarPath);
    },

    // 处理图书封面路径
    getBookCoverPath(coverPath) {
      return getBookCoverPath(coverPath);
    },
    
    setActiveTab(tab) {
      this.activeTab = tab;
    },
    
    getOrderStatusText(status) {
      const statusMap = {
        0: '待付款',
        1: '待发货',
        2: '已发货',
        3: '已完成',
        4: '已取消'
      };
      return statusMap[status] || '未知状态';
    },
    
    // 处理头像文件选择
    handleAvatarChange(event) {
      const file = event.target.files[0];
      if (file) {
        this.selectedFile = file;
        // 预览选中的图片
        const reader = new FileReader();
        reader.onload = (e) => {
          // 只用于预览，不修改editForm.avatar
          this.avatarPreview = e.target.result;
        };
        reader.readAsDataURL(file);
      }
    },
    
    // 上传头像
    async uploadAvatar() {
      if (!this.selectedFile) {
        this.$message.warning('请先选择头像文件');
        return;
      }
      
      try {
        // 创建FormData对象
        const formData = new FormData();
        formData.append('file', this.selectedFile);
        
        // 调用API上传头像
        const response = await userAPI.uploadAvatar(formData);
        if (response.code === 200) {
          this.$message.success('头像上传成功');
          this.selectedFile = null;
          this.avatarPreview = ''; // 清除预览
          // 更新用户信息
          await this.loadUserFullInfo();
        } else {
          this.$message.error(response.message || '头像上传失败');
        }
      } catch (error) {
        console.error('头像上传失败:', error);
        this.$message.error('头像上传失败，请重试');
      }
    },
    
    // 修改密码
    async updatePassword() {
      // 验证密码输入
      if (!this.passwordForm.oldPassword) {
        this.$message.warning('请输入旧密码');
        return;
      }
      
      if (!this.passwordForm.newPassword) {
        this.$message.warning('请输入新密码');
        return;
      }
      
      if (this.passwordForm.newPassword !== this.passwordForm.confirmPassword) {
        this.$message.warning('两次输入的新密码不一致');
        return;
      }
      
      if (this.passwordForm.newPassword.length < 6) {
        this.$message.warning('新密码长度不能少于6位');
        return;
      }
      
      try {
        // 调用API更新密码
        const passwordData = {
          oldPassword: this.passwordForm.oldPassword,
          newPassword: this.passwordForm.newPassword
        };
        
        const response = await userAPI.updatePassword(passwordData);
        console.log('密码修改响应:', response); // 添加调试日志
        
        // 根据实际响应结构调整判断条件
        if (response && response.code === 200) {
          this.$message.success(response.msg || '密码修改成功');
          // 密码修改成功后直接执行退出登录操作
          console.log('密码修改成功，正在退出登录...');
          try {
            // 调用后端登出接口
            await userAPI.logout();
          } catch (logoutError) {
            console.error('登出请求失败:', logoutError);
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
        } else {
          // 处理可能的错误响应
          this.$message.error(response ? (response.msg || '密码修改失败') : '密码修改失败');
        }
      } catch (error) {
        console.error('密码修改失败:', error);
        this.$message.error('密码修改失败，请重试');
      }
    },
    
    async updateProfile() {
      try {
        // 调用API更新用户信息（只更新昵称，不更新头像）
        const updateData = {
          userId: this.editForm.userId,
          nickname: this.editForm.nickname
          // 注意：不包含avatar字段，避免将base64数据发送到服务器
        };
        
        const response = await userAPI.updateUser(updateData);
        if (response.code === 200) {
          this.$message.success('个人信息已更新');
          // 更新用户信息
          await this.loadUserFullInfo();
        } else {
          this.$message.error(response.message || '更新失败');
        }
      } catch (error) {
        console.error('更新个人信息失败:', error);
        this.$message.error('更新个人信息失败，请重试');
      }
    },
    
    async loadUserFullInfo() {
      try {
        // 调用API获取用户完整信息
        const response = await userAPI.getUserFullInfo();
        if (response.code === 200 && response.data) {
          const data = response.data;
          
          // 设置用户基本信息
          this.userInfo = {
            userId: data.user.userId,
            username: data.user.username,
            nickname: data.user.nickname || '',
            avatar: data.user.avatar || '',
            role: data.user.role || 0,
            createTime: data.user.createTime || ''
          };
          
          // 设置编辑表单
          this.editForm = { ...this.userInfo };
          
          // 设置订单信息
          this.orders = data.orderList || [];
          
          // 设置地址信息
          this.addresses = data.addressList || [];
        } else {
          this.$message.error(response.message || '获取用户信息失败');
        }
      } catch (error) {
        console.error('获取用户完整信息失败:', error);
        this.$message.error('获取用户信息失败，请重试');
      }
    },

    // 打开添加地址对话框
    openAddAddressDialog() {
      // 重置表单数据
      this.addressForm = {
        receiver: '',
        phone: '',
        province: '',
        city: '',
        region: '',
        detailAddress: '',
        isDefault: 0
      };
      this.dialogVisible = true;
    },

    // 关闭对话框
    closeDialog() {
      this.dialogVisible = false;
    },

    // 添加地址
    async addAddress() {
      // 表单验证
      if (!this.addressForm.receiver) {
        this.$message.warning('请输入收货人姓名');
        return;
      }
      
      if (!this.addressForm.phone) {
        this.$message.warning('请输入联系电话');
        return;
      }
      
      // 简单的手机号验证
      const phoneRegex = /^1[3-9]\d{9}$/;
      if (!phoneRegex.test(this.addressForm.phone)) {
        this.$message.warning('请输入正确的手机号码');
        return;
      }
      
      if (!this.addressForm.fullAddress) {
        this.$message.warning('请输入完整地址');
        return;
      }
      
      try {
        // 构造地址数据（根据Address实体类结构）
        const addressData = {
          receiver: this.addressForm.receiver,
          phone: this.addressForm.phone,
          fullAddress: this.addressForm.fullAddress,
          isDefault: this.addressForm.isDefault
        };
        
        // 调用API添加地址
        const response = await addressAPI.addAddress(addressData);
        
        if (response.code === 200) {
          this.$message.success('地址添加成功');
          this.closeDialog();
          // 重新加载用户信息以更新地址列表
          await this.loadUserFullInfo();
        } else {
          this.$message.error(response.message || '地址添加失败');
        }
      } catch (error) {
        console.error('添加地址失败:', error);
        this.$message.error('地址添加失败，请重试');
      }
    }
  },
  async mounted() {
    // 检查是否登录，如果没有登录则重定向到登录页
    if (!localStorage.getItem('isLoggedIn')) {
      this.$router.push('/login');
      return;
    }
    
    // 加载用户完整信息
    await this.loadUserFullInfo();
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
  overflow: hidden;
}

.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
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
  cursor: pointer;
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

.tab-content {
  animation: fadeIn 0.3s ease-in-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.section h2 {
  color: #333;
  margin-bottom: 20px;
  font-size: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #eee;
}

/* 个人信息样式 */
.profile-info {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.info-item {
  display: flex;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}

.label {
  font-weight: 500;
  color: #666;
  width: 100px;
  flex-shrink: 0;
}

.value {
  color: #333;
  flex: 1;
}

/* 订单样式 */
.orders-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 地址样式 */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.btn-add-address {
  background-color: #667eea;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.btn-add-address:hover {
  background-color: #5a6fd8;
}

.empty-addresses {
  text-align: center;
  color: #666;
  padding: 40px 0;
}

.addresses-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.address-card {
  border: 1px solid #eee;
  border-radius: 8px;
  padding: 15px;
  background-color: #fafafa;
}

.address-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.receiver {
  font-weight: 500;
  color: #333;
}

.default-tag {
  background-color: #667eea;
  color: white;
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 12px;
}

.address-details {
  color: #666;
}

.phone {
  margin-bottom: 5px;
}

/* 对话框样式 */
.dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.dialog {
  background: white;
  border-radius: 8px;
  width: 500px;
  max-width: 90%;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #eee;
}

.dialog-header h3 {
  margin: 0;
  color: #333;
}

.dialog-close {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #999;
}

.dialog-body {
  padding: 20px;
}

.address-form .form-group {
  margin-bottom: 15px;
}

.address-form label {
  display: block;
  margin-bottom: 5px;
  color: #333;
  font-weight: 500;
}

.address-form input[type="text"] {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  box-sizing: border-box;
}

.address-form .checkbox-group {
  display: flex;
  align-items: center;
}

.address-form .checkbox-group label {
  display: flex;
  align-items: center;
  cursor: pointer;
}

.address-form .checkbox-group input[type="checkbox"] {
  width: auto;
  margin-right: 8px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  padding: 15px 20px;
  border-top: 1px solid #eee;
  gap: 10px;
}

.btn-cancel,
.btn-confirm {
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.btn-cancel {
  background-color: #f1f1f1;
  border: 1px solid #ddd;
  color: #333;
}

.btn-cancel:hover {
  background-color: #e1e1e1;
}

.btn-confirm {
  background-color: #667eea;
  border: none;
  color: white;
}

.btn-confirm:hover {
  background-color: #5a6fd8;
}

.order-card {
  border: 1px solid #eee;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 1px 4px rgba(0,0,0,0.05);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background-color: #f8f9fa;
  border-bottom: 1px solid #eee;
}

.order-no {
  font-weight: 500;
  color: #333;
}

.order-status {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.order-status.status-0 {
  background-color: #fff3cd;
  color: #856404;
}

.order-status.status-1 {
  background-color: #cce5ff;
  color: #004085;
}

.order-status.status-2 {
  background-color: #d1ecf1;
  color: #0c5460;
}

.order-status.status-3 {
  background-color: #d4edda;
  color: #155724;
}

.order-status.status-4 {
  background-color: #f8d7da;
  color: #721c24;
}

.order-items {
  padding: 20px;
  border-bottom: 1px solid #eee;
}

.order-item {
  display: flex;
  gap: 15px;
  padding: 10px 0;
}

.item-image {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
}

.item-details {
  flex: 1;
}

.item-name {
  font-weight: 500;
  margin-bottom: 5px;
}

.item-price {
  color: #e53e3e;
  font-weight: 500;
  margin-bottom: 5px;
}

.item-quantity {
  color: #666;
  font-size: 14px;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
}

.order-total {
  font-weight: 500;
  color: #e53e3e;
}

.order-time {
  color: #666;
  font-size: 14px;
}

.empty-orders {
  text-align: center;
  padding: 40px;
  color: #666;
}

/* 地址样式 */
.addresses-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.address-card {
  border: 1px solid #eee;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.05);
}

.address-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #eee;
}

.receiver {
  font-weight: 500;
  font-size: 16px;
}

.default-tag {
  background-color: #667eea;
  color: white;
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 12px;
}

.phone {
  color: #666;
  margin-bottom: 8px;
}

.address {
  color: #333;
  line-height: 1.5;
}

.empty-addresses {
  text-align: center;
  padding: 40px;
  color: #666;
}

/* 账户设置标签页样式 */
.settings-tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  border-bottom: 1px solid #eee;
  padding-bottom: 10px;
}

.tab-button {
  padding: 8px 16px;
  background-color: #f5f5f5;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s ease;
}

.tab-button:hover {
  background-color: #e0e0e0;
}

.tab-button.active {
  background-color: #667eea;
  color: white;
}

.settings-content {
  padding-top: 20px;
}

/* 表单样式 */
.profile-form,
.password-form {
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

.form-group input,
.form-group select {
  padding: 10px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 16px;
}

.form-group input:disabled {
  background-color: #f5f5f5;
  cursor: not-allowed;
}

.form-group input[type="file"] {
  display: none;
}

.btn-update,
.btn-upload,
.btn-save {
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
  margin-top: 10px;
}

.btn-update:hover,
.btn-upload:hover,
.btn-save:hover {
  background-color: #5a67d8;
}

.btn-save:disabled {
  background-color: #ccc;
  cursor: not-allowed;
}

/* 头像上传样式 */
.avatar-upload {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.current-avatar {
  display: flex;
  align-items: center;
  gap: 15px;
}

.avatar-preview {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
}

.avatar-placeholder {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background-color: #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  font-size: 14px;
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
  
  .profile-info {
    grid-template-columns: 1fr;
  }
  
  .addresses-list {
    grid-template-columns: 1fr;
  }
}
</style>