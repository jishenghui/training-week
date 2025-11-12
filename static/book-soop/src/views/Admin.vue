<template>
  <div class="admin-layout">
    <!-- 侧边栏 -->
    <div class="sidebar">
      <div class="logo">
        <h2>图书商城管理</h2>
      </div>
      <nav class="nav-menu">
        <ul>
          <li :class="{ active: activeMenu === 'dashboard' }" @click="setActiveMenu('dashboard')">
            <i class="icon-dashboard"></i>
            <span>仪表盘</span>
          </li>
          <li :class="{ active: activeMenu === 'books' }" @click="setActiveMenu('books')">
            <i class="icon-book"></i>
            <span>图书管理</span>
          </li>
          <li :class="{ active: activeMenu === 'users' }" @click="setActiveMenu('users')">
            <i class="icon-user"></i>
            <span>用户管理</span>
          </li>
          <li :class="{ active: activeMenu === 'orders' }" @click="setActiveMenu('orders')">
            <i class="icon-order"></i>
            <span>订单管理</span>
          </li>
          <li :class="{ active: activeMenu === 'categories' }" @click="setActiveMenu('categories')">
            <i class="icon-category"></i>
            <span>分类管理</span>
          </li>
        </ul>
      </nav>
    </div>

    <!-- 主内容区域 -->
    <div class="main-content">
      <!-- 顶部导航 -->
      <header class="top-nav">
        <div class="nav-left">
          <button class="menu-toggle" @click="toggleSidebar">
            <i class="icon-menu"></i>
          </button>
        </div>
        <div class="nav-right">
          <button class="btn-logout" @click="logout">退出登录</button>
        </div>
      </header>

      <!-- 内容区域 -->
      <div class="content">
        <!-- 仪表盘 -->
        <div v-if="activeMenu === 'dashboard'" class="dashboard">
          <h1>管理仪表盘</h1>
          <div class="stats">
            <div class="stat-card">
              <h3>总用户数</h3>
              <p>{{ stats.users }}</p>
            </div>
            <div class="stat-card">
              <h3>总图书数</h3>
              <p>{{ stats.books }}</p>
            </div>
            <div class="stat-card">
              <h3>总订单数</h3>
              <p>{{ stats.orders }}</p>
            </div>
          </div>
        </div>

        <!-- 图书管理 -->
        <div v-if="activeMenu === 'books'" class="books-management">
          <h1>图书管理</h1>
          <div class="actions">
            <button class="btn-primary" @click="showAddBookModal">添加图书</button>
          </div>
          <div class="table-container">
            <table>
              <thead>
                <tr>
                  <th>封面</th>
                  <th>书名</th>
                  <th>作者</th>
                  <th>价格</th>
                  <th>库存</th>
                  <th>分类</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="book in books" :key="book.bookId">
                  <td>
                    <img :src="getImageUrl(book.coverImage)" :alt="book.bookName" class="book-cover" v-if="book.coverImage">
                    <span v-else>无图片</span>
                  </td>
                  <td>{{ book.bookName }}</td>
                  <td>{{ book.author }}</td>
                  <td>¥{{ book.price }}</td>
                  <td>{{ book.stock }}</td>
                  <td>{{ book.categoryName }}</td>
                  <td>
                    <button class="btn-edit" @click="editBook(book)">编辑</button>
                    <button class="btn-delete" @click="deleteBook(book.bookId)">删除</button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <!-- 用户管理 -->
        <div v-if="activeMenu === 'users'" class="users-management">
          <h1>用户管理</h1>
          <div class="table-container">
            <table>
              <thead>
                <tr>
                  <th>头像</th>
                  <th>用户名</th>
                  <th>邮箱</th>
                  <th>角色</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="user in users" :key="user.id">
                  <td>
                    <img :src="getImageUrl(user.avatar)" :alt="user.username" class="user-avatar" v-if="user.avatar">
                    <span v-else>无头像</span>
                  </td>
                  <td>{{ user.username }}</td>
                  <td>{{ user.email }}</td>
                  <td>{{ user.role === 1 ? '管理员' : '普通用户' }}</td>
                  <td>
                    <button class="btn-edit" @click="editUser(user)">编辑</button>
                    <button class="btn-delete" @click="deleteUser(user.id)">删除</button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <!-- 订单管理 -->
        <div v-if="activeMenu === 'orders'" class="orders-management">
          <h1>订单管理</h1>
          <div class="table-container">
            <table>
              <thead>
                <tr>
                  <th>订单号</th>
                  <th>用户</th>
                  <th>收货人</th>
                  <th>联系电话</th>
                  <th>收货地址</th>
                  <th>总价</th>
                  <th>状态</th>
                  <th>创建时间</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="order in orders" :key="order.id">
                  <td>{{ order.orderNumber }}</td>
                  <td>{{ order.username }}</td>
                  <td>{{ order.receiver }}</td>
                  <td>{{ order.phone }}</td>
                  <td>{{ order.fullAddress }}</td>
                  <td>¥{{ order.totalAmount }}</td>
                  <td>{{ getOrderStatusText(order.status) }}</td>
                  <td>{{ formatDate(order.createTime) }}</td>
                  <td>
                    <button class="btn-view" @click="viewOrder(order)">查看</button>
                    <button class="btn-edit" @click="editOrder(order)">编辑</button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <!-- 分类管理 -->
        <div v-if="activeMenu === 'categories'" class="categories-management">
          <h1>分类管理</h1>
          <div class="actions">
            <button class="btn-primary" @click="showAddCategoryModal">添加分类</button>
          </div>
          <div class="table-container">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>分类名称</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="category in categories" :key="category.categoryId">
                  <td>{{ category.categoryId }}</td>
                  <td>{{ category.categoryName }}</td>
                  <td>
                    <button class="btn-edit" @click="editCategory(category)">编辑</button>
                    <button class="btn-delete" @click="deleteCategory(category.categoryId)">删除</button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>

    <!-- 编辑用户模态框 -->
    <div class="modal" v-if="showUserModal">
      <div class="modal-content">
        <div class="modal-header">
          <h2>编辑用户</h2>
          <button class="close-btn" @click="showUserModal = false">&times;</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="saveUser">
            <div class="form-group">
              <label>用户名:</label>
              <input type="text" v-model="userForm.username" required>
            </div>
            <div class="form-group">
              <label>昵称:</label>
              <input type="text" v-model="userForm.nickname">
            </div>
            <div class="form-group">
              <label>邮箱:</label>
              <input type="email" v-model="userForm.email">
            </div>
            <div class="form-group">
              <label>电话:</label>
              <input type="text" v-model="userForm.phone">
            </div>
            <div class="form-group">
              <label>角色:</label>
              <select v-model="userForm.role">
                <option :value="0">普通用户</option>
                <option :value="1">管理员</option>
              </select>
            </div>
            <div class="form-actions">
              <button type="button" class="btn-secondary" @click="showUserModal = false">取消</button>
              <button type="submit" class="btn-primary">保存</button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- 添加/编辑图书模态框 -->
    <div class="modal" v-if="showBookModal">
      <div class="modal-content">
        <div class="modal-header">
          <h2>{{ editingBook ? '编辑图书' : '添加图书' }}</h2>
          <button class="close-btn" @click="closeBookModal">&times;</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="saveBook">
            <div class="form-group">
              <label>书名:</label>
              <input type="text" v-model="bookForm.bookName" required>
            </div>
            <div class="form-group">
              <label>作者:</label>
              <input type="text" v-model="bookForm.author" required>
            </div>
            <div class="form-group">
              <label>价格:</label>
              <input type="number" step="0.01" v-model="bookForm.price" required>
            </div>
            <div class="form-group">
              <label>库存:</label>
              <input type="number" v-model="bookForm.stock" required>
            </div>
            <div class="form-group">
              <label>分类:</label>
              <select v-model="bookForm.categoryId" required>
                <option v-for="category in categories" :key="category.categoryId" :value="category.categoryId">
                  {{ category.categoryName }}
                </option>
              </select>
            </div>
            <div class="form-group">
              <label>封面图片:</label>
              <input type="file" @change="handleImageUpload" accept="image/*">
              <div v-if="bookForm.coverImage" class="image-preview">
                <img :src="getImageUrl(bookForm.coverImage)" :alt="bookForm.bookName" class="preview-image">
              </div>
            </div>
            <div class="form-group">
              <label>描述:</label>
              <textarea v-model="bookForm.description"></textarea>
            </div>
            <div class="form-actions">
              <button type="button" class="btn-secondary" @click="closeBookModal">取消</button>
              <button type="submit" class="btn-primary">{{ editingBook ? '更新' : '添加' }}</button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- 添加/编辑分类模态框 -->
    <div class="modal" v-if="showCategoryModal">
      <div class="modal-content">
        <div class="modal-header">
          <h2>{{ editingCategory ? '编辑分类' : '添加分类' }}</h2>
          <button class="close-btn" @click="closeCategoryModal">&times;</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="saveCategory">
            <div class="form-group">
              <label>分类名称:</label>
              <input type="text" v-model="categoryForm.categoryName" required>
            </div>
            <div class="form-actions">
              <button type="button" class="btn-secondary" @click="closeCategoryModal">取消</button>
              <button type="submit" class="btn-primary">{{ editingCategory ? '更新' : '添加' }}</button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- 订单详情模态框 -->
    <div class="modal" v-if="showOrderDetailModal">
      <div class="modal-content order-detail-modal">
        <div class="modal-header">
          <h2>订单详情</h2>
          <button class="close-btn" @click="showOrderDetailModal = false">&times;</button>
        </div>
        <div class="modal-body" v-if="selectedOrder">
          <!-- 订单基本信息 -->
          <div class="order-basic-info">
            <div class="info-row">
              <span class="label">订单号：</span>
              <span>{{ selectedOrder.orderNumber }}</span>
            </div>
            <div class="info-row">
              <span class="label">用户：</span>
              <span>{{ selectedOrder.username }}</span>
            </div>
            <div class="info-row">
              <span class="label">收货人：</span>
              <span>{{ selectedOrder.receiver }}</span>
            </div>
            <div class="info-row">
              <span class="label">联系电话：</span>
              <span>{{ selectedOrder.phone }}</span>
            </div>
            <div class="info-row">
              <span class="label">收货地址：</span>
              <span>{{ selectedOrder.fullAddress }}</span>
            </div>
            <div class="info-row">
              <span class="label">总价：</span>
              <span class="total-amount">¥{{ selectedOrder.totalAmount }}</span>
            </div>
            <div class="info-row">
              <span class="label">状态：</span>
              <span>{{ getOrderStatusText(selectedOrder.status) }}</span>
            </div>
            <div class="info-row">
              <span class="label">创建时间：</span>
              <span>{{ formatDate(selectedOrder.createTime) }}</span>
            </div>
          </div>

          <!-- 订单商品 -->
          <div class="order-items-section">
            <h3>商品信息</h3>
            <div class="order-items">
              <div v-for="item in selectedOrder.orderItems" :key="item.itemId" class="order-item">
                <div class="item-info">
                  <div class="item-name">{{ item.bookName }}</div>
                  <div class="item-price">单价：¥{{ item.price }}</div>
                  <div class="item-quantity">数量：{{ item.quantity }}</div>
                  <div class="item-total">小计：¥{{ item.totalPrice }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../api/index.js';
import { getImagePath } from '../utils/image.js';

export default {
  name: 'Admin',
  data() {
    return {
      activeMenu: 'dashboard',
      sidebarCollapsed: false,
      stats: {
        users: 0,
        books: 0,
        orders: 0
      },
      books: [],
      users: [],
      orders: [],
      categories: [],
      showBookModal: false,
      showCategoryModal: false,
      showUserModal: false,
      showOrderDetailModal: false, // 订单详情模态框显示状态
      selectedOrder: null, // 选中的订单
      editingBook: null,
      editingCategory: null,
      bookForm: {
        bookId: null,
        bookName: '',
        author: '',
        price: 0,
        stock: 0,
        categoryId: '',
        coverImage: '',
        description: ''
      },
      categoryForm: {
        categoryId: null,
        categoryName: ''
      },
      userForm: {
        userId: null,
        username: '',
        nickname: '',
        email: '',
        phone: '',
        role: 0
      }
    };
  },
  methods: {
    setActiveMenu(menu) {
      this.activeMenu = menu;
      // 切换菜单时加载对应数据
      switch (menu) {
        case 'books':
          this.loadBooks();
          break;
        case 'users':
          this.loadUsers();
          break;
        case 'orders':
          this.loadOrders();
          break;
        case 'categories':
          this.loadCategories();
          break;
      }
    },
    toggleSidebar() {
      this.sidebarCollapsed = !this.sidebarCollapsed;
    },
    goHome() {
      this.$router.push('/');
    },
    logout() {
      // 调用API登出
      api.user.logout().then(() => {
        // 清除本地登录状态
        localStorage.removeItem('token');
        localStorage.removeItem('username');
        localStorage.removeItem('userInfo');
        localStorage.removeItem('isLoggedIn');
        // 重定向到首页
        this.$router.push('/');
      }).catch(error => {
        console.error('登出失败:', error);
        // 即使API调用失败，也清除本地状态并跳转到首页
        localStorage.removeItem('token');
        localStorage.removeItem('username');
        localStorage.removeItem('userInfo');
        localStorage.removeItem('isLoggedIn');
        this.$router.push('/');
      });
    },
    getImageUrl(imagePath) {
      return getImagePath(imagePath);
    },
    formatDate(date) {
      if (!date) return '';
      return new Date(date).toLocaleDateString();
    },
    getOrderStatusText(status) {
      switch (status) {
        case 0: return '待付款';
        case 1: return '已付款';
        case 2: return '已发货';
        case 3: return '已完成';
        case 4: return '已取消';
        default: return '未知状态';
      }
    },
    showAddBookModal() {
      this.editingBook = null;
      this.bookForm = {
        bookId: null,
        bookName: '',
        author: '',
        price: 0,
        stock: 0,
        categoryId: '',
        coverImage: '',
        description: ''
      };
      this.showBookModal = true;
    },
    closeBookModal() {
      this.showBookModal = false;
    },
    showAddCategoryModal() {
      this.editingCategory = null;
      this.categoryForm = { 
        categoryId: null,
        categoryName: '',
        parentId: 0  // 添加parentId字段，默认为0表示顶级分类
      };
      this.showCategoryModal = true;
    },
    editCategory(category) {
      this.editingCategory = category;
      // 映射字段名，确保与后端API一致
      this.categoryForm = { 
        categoryId: category.categoryId,
        categoryName: category.categoryName,
        parentId: category.parentId || 0
      };
      this.showCategoryModal = true;
    },
    closeCategoryModal() {
      this.showCategoryModal = false;
    },
    editBook(book) {
      this.editingBook = book;
      // 映射字段名
      this.bookForm = {
        bookId: book.bookId,
        bookName: book.bookName,
        author: book.author,
        price: book.price,
        stock: book.stock,
        categoryId: book.categoryId,
        coverImage: book.coverImage,
        description: book.description
      };
      this.showBookModal = true;
    },
    editCategory(category) {
      this.editingCategory = category;
      // 映射字段名
      this.categoryForm = { 
        categoryId: category.categoryId,
        categoryName: category.categoryName 
      };
      this.showCategoryModal = true;
    },
    async saveBook() {
      try {
        let response;
        // 根据是否有bookId判断是添加还是更新
        if (this.bookForm.bookId) {
          // 更新图书
          response = await api.book.updateBook(this.bookForm);
        } else {
          // 添加图书
          response = await api.book.addBook(this.bookForm);
        }
        
        if (response.code === 200) {
          this.$message.success(this.bookForm.bookId ? '更新成功' : '添加成功');
          this.closeBookModal();
          // 重新加载图书列表
          await this.loadBooks();
        } else {
          this.$message.error(response.msg || '操作失败');
        }
      } catch (error) {
        console.error('保存图书失败:', error);
        this.$message.error('保存图书失败: ' + (error.message || '未知错误'));
      }
    },
    async saveCategory() {
      try {
        let response;
        // 根据是否有categoryId判断是添加还是更新
        if (this.categoryForm.categoryId) {
          // 更新分类
          response = await api.bookCategory.updateCategory(this.categoryForm.categoryId, this.categoryForm);
        } else {
          // 添加分类
          response = await api.bookCategory.addCategory(this.categoryForm);
        }
        
        if (response.code === 200) {
          this.$message.success(this.categoryForm.categoryId ? '更新成功' : '添加成功');
          this.closeCategoryModal();
          // 重新加载分类列表
          await this.loadCategories();
        } else {
          this.$message.error(response.msg || '操作失败');
        }
      } catch (error) {
        console.error('保存分类失败:', error);
        this.$message.error('保存分类失败: ' + (error.message || '未知错误'));
      }
    },
    async deleteBook(id) {
      if (confirm('确定要删除这本书吗？')) {
        try {
          const response = await api.book.deleteBook({ bookId: id });
          if (response.code === 200) {
            this.$message.success('删除成功');
            // 重新加载图书列表
            await this.loadBooks();
          } else {
            this.$message.error(response.msg || '删除失败');
          }
        } catch (error) {
          console.error('删除图书失败:', error);
          this.$message.error('删除图书失败: ' + (error.message || '未知错误'));
        }
      }
    },
    async deleteCategory(id) {
      if (confirm('确定要删除这个分类吗？')) {
        try {
          const response = await api.bookCategory.deleteCategory(id);
          if (response.code === 200) {
            this.$message.success('删除成功');
            // 重新加载分类列表
            await this.loadCategories();
          } else {
            this.$message.error(response.msg || '删除失败');
          }
        } catch (error) {
          console.error('删除分类失败:', error);
          this.$message.error('删除分类失败: ' + (error.message || '未知错误'));
        }
      }
    },
    editUser(user) {
      // 实现编辑用户功能
      // 将用户信息填充到表单中
      this.userForm = {
        userId: user.userId,
        username: user.username,
        nickname: user.nickname || '',
        email: user.email || '',
        phone: user.phone || '',
        role: user.role || 0
      };
      // 显示编辑用户模态框
      this.showUserModal = true;
    },
    async saveUser() {
      try {
        // 调用API更新用户信息
        const response = await api.user.updateUser(this.userForm);
        if (response.code === 200) {
          this.$message.success('用户信息更新成功');
          this.showUserModal = false;
          // 重新加载用户列表
          await this.loadUsers();
        } else {
          this.$message.error(response.msg || '更新失败');
        }
      } catch (error) {
        console.error('更新用户信息失败:', error);
        this.$message.error('更新用户信息失败: ' + (error.message || '未知错误'));
      }
    },
    async deleteUser(id) {
      if (confirm('确定要删除这个用户吗？')) {
        try {
          const response = await api.user.deleteUser(id);
          if (response.code === 200) {
            this.$message.success('删除成功');
            // 重新加载用户列表
            await this.loadUsers();
          } else {
            this.$message.error(response.msg || '删除失败');
          }
        } catch (error) {
          console.error('删除用户失败:', error);
          this.$message.error('删除用户失败: ' + (error.message || '未知错误'));
        }
      }
    },
    async viewOrder(order) {
      // 直接使用传入的订单数据，无需发送额外请求
      this.selectedOrder = order;
      this.showOrderDetailModal = true;
    },
    async editOrder(order) {
      // 这里应该弹出一个模态框让用户编辑订单状态
      const newStatus = prompt('请输入新的订单状态 (0:待付款, 1:已付款, 2:已发货, 3:已完成, 4:已取消):', order.status);
      if (newStatus !== null) {
        try {
          // 调用API更新订单状态
          const response = await api.order.updateOrderStatus(order.id, parseInt(newStatus));
          if (response.code === 200) {
            this.$message.success('订单状态更新成功');
            // 重新加载订单列表
            await this.loadOrders();
          } else {
            this.$message.error(response.msg || '更新订单状态失败');
          }
        } catch (error) {
          console.error('更新订单状态失败:', error);
          this.$message.error('更新订单状态失败: ' + (error.message || '未知错误'));
        }
      }
    },
    async handleImageUpload(event) {
      const file = event.target.files[0];
      if (file) {
        // 创建FormData对象
        const formData = new FormData();
        formData.append('file', file);
        
        try {
          // 调用图书封面上传接口
          const response = await api.book.uploadCover(formData);
          if (response.code === 200 && response.data) {
            // 上传成功，设置返回的文件路径
            this.bookForm.coverImage = response.data;
            this.$message.success('图片上传成功');
          } else {
            this.$message.error(response.msg || '图片上传失败');
          }
        } catch (error) {
          console.error('图片上传失败:', error);
          this.$message.error('图片上传失败: ' + (error.message || '未知错误'));
        }
      }
    },
    // 加载图书数据
    async loadBooks() {
      try {
        const response = await api.book.getBookList();
        if (response.code === 200 && response.data) {
          this.books = response.data;
        } else {
          this.books = [];
          this.$message.error('获取图书列表失败');
        }
      } catch (error) {
        console.error('获取图书列表失败:', error);
        this.books = [];
        this.$message.error('获取图书列表失败: ' + (error.message || '未知错误'));
      }
    },
    // 加载用户数据
    async loadUsers() {
      try {
        const response = await api.user.getUserList();
        if (response.code === 200 && response.data) {
          this.users = response.data;
        } else {
          this.users = [];
          this.$message.error('获取用户列表失败');
        }
      } catch (error) {
        console.error('获取用户列表失败:', error);
        this.users = [];
        this.$message.error('获取用户列表失败: ' + (error.message || '未知错误'));
      }
    },
    // 加载订单数据
    async loadOrders() {
      try {
        const response = await api.order.getAdminOrderList();
        if (response.code === 200 && response.data) {
          this.orders = response.data;
        } else {
          this.orders = [];
          this.$message.error('获取订单列表失败');
        }
      } catch (error) {
        console.error('获取订单列表失败:', error);
        this.orders = [];
        this.$message.error('获取订单列表失败: ' + (error.message || '未知错误'));
      }
    },
    // 加载分类数据
    async loadCategories() {
      try {
        const response = await api.bookCategory.getCategoryList();
        if (response.code === 200 && response.data) {
          this.categories = response.data;
        } else {
          this.categories = [];
          this.$message.error('获取分类列表失败');
        }
      } catch (error) {
        console.error('获取分类列表失败:', error);
        this.categories = [];
        this.$message.error('获取分类列表失败: ' + (error.message || '未知错误'));
      }
    }
  },
  mounted() {
    console.log('管理员页面已加载');
    // 加载初始数据
    this.loadBooks();
    this.loadUsers();
    this.loadOrders();
    this.loadCategories();
    
    // 初始化统计数据
    this.stats = {
      users: this.users.length,
      books: this.books.length,
      orders: this.orders.length
    };
  }
};
</script>

<style scoped>
.admin-layout {
  display: flex;
  height: 100vh;
  font-family: 'Arial', sans-serif;
}

.sidebar {
  width: 250px;
  background-color: #2c3e50;
  color: white;
  transition: all 0.3s;
  overflow-y: auto;
}

.sidebar.collapsed {
  width: 60px;
}

.logo {
  padding: 20px;
  text-align: center;
  border-bottom: 1px solid #34495e;
}

.logo h2 {
  margin: 0;
  font-size: 1.2em;
}

.nav-menu ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.nav-menu li {
  padding: 15px 20px;
  cursor: pointer;
  display: flex;
  align-items: center;
  transition: background-color 0.3s;
}

.nav-menu li:hover,
.nav-menu li.active {
  background-color: #34495e;
}

.nav-menu li span {
  margin-left: 10px;
}

.sidebar.collapsed .nav-menu li span {
  display: none;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.top-nav {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background-color: white;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  z-index: 100;
}

.menu-toggle {
  background: none;
  border: none;
  font-size: 1.5em;
  cursor: pointer;
  color: #333;
}

.btn-logout {
  padding: 8px 16px;
  background-color: #e74c3c;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.btn-logout:hover {
  background-color: #c0392b;
}

.content {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  background-color: #f5f5f5;
}

.stats {
  display: flex;
  gap: 20px;
  margin-top: 20px;
}

.stat-card {
  flex: 1;
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  text-align: center;
}

.stat-card h3 {
  margin-top: 0;
  color: #7f8c8d;
}

.stat-card p {
  font-size: 2em;
  font-weight: bold;
  color: #2c3e50;
  margin: 10px 0 0;
}

.actions {
  margin: 20px 0;
}

.btn-primary {
  padding: 10px 20px;
  background-color: #3498db;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.btn-primary:hover {
  background-color: #2980b9;
}

.btn-secondary {
  padding: 10px 20px;
  background-color: #95a5a6;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  margin-right: 10px;
}

.btn-secondary:hover {
  background-color: #7f8c8d;
}

.btn-edit {
  padding: 5px 10px;
  background-color: #f39c12;
  color: white;
  border: none;
  border-radius: 3px;
  cursor: pointer;
  margin-right: 5px;
}

.btn-edit:hover {
  background-color: #d35400;
}

.btn-delete {
  padding: 5px 10px;
  background-color: #e74c3c;
  color: white;
  border: none;
  border-radius: 3px;
  cursor: pointer;
}

.btn-delete:hover {
  background-color: #c0392b;
}

.btn-view {
  padding: 5px 10px;
  background-color: #3498db;
  color: white;
  border: none;
  border-radius: 3px;
  cursor: pointer;
  margin-right: 5px;
}

.btn-view:hover {
  background-color: #2980b9;
}

.table-container {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  overflow: hidden;
}

table {
  width: 100%;
  border-collapse: collapse;
}

th, td {
  padding: 12px 15px;
  text-align: left;
  border-bottom: 1px solid #eee;
}

th {
  background-color: #f8f9fa;
  font-weight: 600;
  color: #495057;
}

.book-cover, .user-avatar {
  width: 50px;
  height: 50px;
  object-fit: cover;
  border-radius: 4px;
}

.modal {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0,0,0,0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 8px;
  width: 90%;
  max-width: 600px;
  max-height: 90vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #eee;
}

.modal-header h2 {
  margin: 0;
}

.close-btn {
  background: none;
  border: none;
  font-size: 1.5em;
  cursor: pointer;
  color: #aaa;
}

.close-btn:hover {
  color: #333;
}

.modal-body {
  padding: 20px;
}

.form-group {
  margin-bottom: 15px;
}

.form-group label {
  display: block;
  margin-bottom: 5px;
  font-weight: 500;
}

.form-group input,
.form-group select,
.form-group textarea {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  box-sizing: border-box;
}

.form-group textarea {
  min-height: 100px;
  resize: vertical;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}

.image-preview {
  margin-top: 10px;
}

.preview-image {
  max-width: 200px;
  max-height: 200px;
  object-fit: contain;
}

/* 订单详情模态框样式 */
.order-detail-modal {
  max-width: 800px;
}

.order-basic-info {
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f8f9fa;
  border-radius: 4px;
}

.info-row {
  display: flex;
  margin-bottom: 10px;
}

.info-row .label {
  font-weight: bold;
  width: 100px;
}

.total-amount {
  font-size: 1.2em;
  font-weight: bold;
  color: #e74c3c;
}

.order-items-section h3 {
  margin-top: 20px;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #eee;
}

.order-item {
  display: flex;
  padding: 15px;
  border: 1px solid #eee;
  border-radius: 4px;
  margin-bottom: 10px;
}

.item-info {
  flex: 1;
}

.item-name {
  font-weight: bold;
  margin-bottom: 5px;
}

.item-price, .item-quantity, .item-total {
  margin-bottom: 3px;
  font-size: 0.9em;
  color: #666;
}

.item-total {
  font-weight: bold;
  color: #333;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .admin-layout {
    flex-direction: column;
  }
  
  .sidebar {
    width: 100%;
    height: auto;
  }
  
  .main-content {
    height: calc(100vh - 60px);
  }
  
  .stats {
    flex-direction: column;
  }
  
  .order-detail-modal {
    width: 95%;
    max-width: 95%;
  }
  
  .info-row {
    flex-direction: column;
  }
  
  .info-row .label {
    width: auto;
    margin-bottom: 5px;
  }
}
</style>