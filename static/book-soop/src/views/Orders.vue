<template>
  <div class="orders">
    <h1>我的订单</h1>
    <div class="orders-container">
      <!-- 订单筛选 -->
      <div class="order-filters">
        <button 
          v-for="filter in filters" 
          :key="filter.value"
          :class="{ active: activeFilter === filter.value }"
          @click="activeFilter = filter.value"
          class="filter-btn"
        >
          {{ filter.label }}
        </button>
      </div>
      <!-- 订单列表 -->
      <div class="orders-list">
        <div v-if="filteredOrders.length === 0" class="empty-orders">
          <p>暂无订单记录</p>
          <router-link to="/" class="go-shopping">去购物</router-link>
        </div>
        <div 
          v-for="order in filteredOrders" 
          :key="order.id"
          class="order-item"
        >
          <div class="order-header">
            <span class="order-id">订单号：{{ order.orderId }}</span>
            <span class="order-time">{{ formatDate(order.createTime) }}</span>
            <span class="order-status" :class="`status-${order.status}`">{{ getStatusText(order.status) }}</span>
          </div>
          <div class="order-items">
            <div 
              v-for="item in order.items" 
              :key="item.id"
              class="order-product">
              <div class="product-cover">{{ item.title }}</div>
              <div class="product-info">
                <div class="product-title">{{ item.title }}</div>
                <div class="product-author">{{ item.author }}</div>
                <div class="product-price">¥{{ item.price }}</div>
              </div>
              <div class="product-quantity">×{{ item.quantity }}</div>
              <div class="product-subtotal">¥{{ (item.price * item.quantity).toFixed(2) }}</div>
            </div>
          </div>
          <div class="order-footer">
            <div class="order-total">
              共{{ order.items.length }}件商品 合计：
              <span class="total-price">¥{{ order.totalAmount.toFixed(2) }}</span>
            </div>
            <div class="order-actions">
              <button 
                v-if="order.status === 'pending_payment'"
                @click="payOrder(order.id)"
                class="btn-pay"
              >立即支付</button>
              <button 
                v-if="order.status === 'pending_payment'"
                @click="cancelOrder(order.id)"
                class="btn-cancel"
              >取消订单</button>
              <button 
                v-if="order.status === 'pending_receipt'"
                @click="confirmReceipt(order.id)"
                class="btn-receipt"
              >确认收货</button>
              <button 
                v-if="order.status === 'completed'"
                @click="reviewOrder(order.id)"
                class="btn-review"
              >评价商品</button>
              <button 
                v-if="order.status !== 'canceled'"
                @click="viewOrderDetail(order.id)"
                class="btn-detail"
              >订单详情</button>
              <button 
                v-if="order.status !== 'canceled'"
                @click="rebuy(order.id)"
                class="btn-rebuy"
              >再次购买</button>
            </div>
          </div>
        </div>
      </div>
      <!-- 分页 -->
      <div v-if="filteredOrders.length > 0" class="pagination">
        <button 
          @click="currentPage = currentPage - 1"
          :disabled="currentPage === 1"
          class="page-btn"
        >上一页</button>
        <button 
          v-for="page in totalPages" 
          :key="page"
          :class="{ active: currentPage === page }"
          @click="currentPage = page"
          class="page-btn"
        >{{ page }}</button>
        <button 
          @click="currentPage = currentPage + 1"
          :disabled="currentPage === totalPages"
          class="page-btn"
        >下一页</button>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Orders',
  data() {
    return {
      activeFilter: 'all',
      currentPage: 1,
      pageSize: 10,
      orders: [
        {
          id: 1,
          orderId: 'SO202406010001',
          createTime: new Date('2024-06-01T10:30:00'),
          status: 'completed',
          totalAmount: 327.00,
          items: [
            { id: 1, title: 'JavaScript高级程序设计', author: 'Matt Frisbie', price: 129.00, quantity: 1 },
            { id: 2, title: 'Vue.js设计与实现', author: '霍春阳', price: 99.00, quantity: 2 }
          ]
        },
        {
          id: 2,
          orderId: 'SO202405280002',
          createTime: new Date('2024-05-28T15:45:00'),
          status: 'pending_payment',
          totalAmount: 89.00,
          items: [
            { id: 3, title: 'TypeScript实战', author: '张浩然', price: 89.00, quantity: 1 }
          ]
        },
        {
          id: 3,
          orderId: 'SO202405200003',
          createTime: new Date('2024-05-20T18:20:00'),
          status: 'pending_receipt',
          totalAmount: 218.00,
          items: [
            { id: 4, title: 'React设计模式与最佳实践', author: 'Michele Bertoli', price: 109.00, quantity: 2 }
          ]
        },
        {
          id: 4,
          orderId: 'SO202405150004',
          createTime: new Date('2024-05-15T09:10:00'),
          status: 'canceled',
          totalAmount: 198.00,
          items: [
            { id: 5, title: '前端性能优化实战', author: '李兵', price: 99.00, quantity: 2 }
          ]
        }
      ],
      filters: [
        { label: '全部订单', value: 'all' },
        { label: '待付款', value: 'pending_payment' },
        { label: '待收货', value: 'pending_receipt' },
        { label: '已完成', value: 'completed' },
        { label: '已取消', value: 'canceled' }
      ]
    }
  },
  computed: {
    filteredOrders() {
      let filtered = this.orders;
      if (this.activeFilter !== 'all') {
        filtered = this.orders.filter(order => order.status === this.activeFilter);
      }
      // 按创建时间降序排序
      filtered.sort((a, b) => b.createTime - a.createTime);
      // 分页
      const start = (this.currentPage - 1) * this.pageSize;
      const end = start + this.pageSize;
      return filtered.slice(start, end);
    },
    totalPages() {
      let filtered = this.orders;
      if (this.activeFilter !== 'all') {
        filtered = this.orders.filter(order => order.status === this.activeFilter);
      }
      return Math.ceil(filtered.length / this.pageSize);
    }
  },
  methods: {
    formatDate(date) {
      const d = new Date(date);
      return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`;
    },
    getStatusText(status) {
      const statusMap = {
        pending_payment: '待付款',
        pending_receipt: '待收货',
        completed: '已完成',
        canceled: '已取消'
      };
      return statusMap[status] || '未知状态';
    },
    payOrder(orderId) {
      console.log('支付订单:', orderId);
      alert('跳转到支付页面');
    },
    cancelOrder(orderId) {
      console.log('取消订单:', orderId);
      if (confirm('确定要取消这个订单吗？')) {
        const order = this.orders.find(o => o.id === orderId);
        if (order) {
          order.status = 'canceled';
        }
      }
    },
    confirmReceipt(orderId) {
      console.log('确认收货:', orderId);
      if (confirm('确认已收到商品吗？')) {
        const order = this.orders.find(o => o.id === orderId);
        if (order) {
          order.status = 'completed';
        }
      }
    },
    reviewOrder(orderId) {
      console.log('评价订单:', orderId);
      alert('跳转到评价页面');
    },
    viewOrderDetail(orderId) {
      console.log('查看订单详情:', orderId);
      this.$router.push(`/order/${orderId}`);
    },
    rebuy(orderId) {
      console.log('再次购买:', orderId);
      const order = this.orders.find(o => o.id === orderId);
      if (order) {
        // 这里可以将商品添加到购物车
        console.log('将以下商品添加到购物车:', order.items);
        alert('商品已添加到购物车');
      }
    }
  },
  mounted() {
    // 检查是否登录（与路由守卫保持一致）
    const isLoggedIn = localStorage.getItem('bookUser') || localStorage.getItem('isLoggedIn') === 'true';
    if (!isLoggedIn) {
      this.$router.push('/login');
    }
  },
  watch: {
    // 当筛选条件改变时，重置为第一页
    activeFilter() {
      this.currentPage = 1;
    }
  }
}
</script>

<style scoped>
.orders {
  padding: 20px;
}

h1 {
  color: #333;
  margin-bottom: 30px;
}

.orders-container {
  max-width: 1200px;
  margin: 0 auto;
}

.order-filters {
  display: flex;
  gap: 20px;
  margin-bottom: 30px;
  background-color: white;
  padding: 15px 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.filter-btn {
  padding: 10px 20px;
  border: none;
  background-color: transparent;
  color: #666;
  font-size: 16px;
  cursor: pointer;
  position: relative;
  transition: color 0.3s ease;
}

.filter-btn:hover {
  color: #667eea;
}

.filter-btn.active {
  color: #667eea;
  font-weight: bold;
}

.filter-btn.active::after {
  content: '';
  position: absolute;
  bottom: -15px;
  left: 0;
  width: 100%;
  height: 3px;
  background-color: #667eea;
  border-radius: 3px;
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.empty-orders {
  text-align: center;
  padding: 80px 0;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.empty-orders p {
  color: #666;
  font-size: 18px;
  margin-bottom: 20px;
}

.go-shopping {
  display: inline-block;
  padding: 12px 30px;
  background-color: #667eea;
  color: white;
  text-decoration: none;
  border-radius: 4px;
  font-size: 16px;
  transition: background-color 0.3s ease;
}

.go-shopping:hover {
  background-color: #5a67d8;
}

.order-item {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  overflow: hidden;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background-color: #f8f9fa;
  border-bottom: 1px solid #e0e0e0;
}

.order-id {
  font-weight: bold;
  color: #333;
}

.order-time {
  color: #666;
}

.order-status {
  font-weight: bold;
}

.status-pending_payment {
  color: #ff9800;
}

.status-pending_receipt {
  color: #2196f3;
}

.status-completed {
  color: #4caf50;
}

.status-canceled {
  color: #9e9e9e;
}

.order-items {
  padding: 20px;
  border-bottom: 1px solid #e0e0e0;
}

.order-product {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 15px 0;
  border-bottom: 1px dashed #f0f0f0;
}

.order-product:last-child {
  border-bottom: none;
}

.product-cover {
  width: 80px;
  height: 100px;
  background-color: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 10px;
  text-align: center;
  font-size: 12px;
}

.product-info {
  flex: 1;
}

.product-title {
  color: #333;
  font-weight: 500;
  margin-bottom: 5px;
}

.product-author {
  color: #666;
  font-size: 14px;
  margin-bottom: 5px;
}

.product-price {
  color: #333;
  font-weight: bold;
}

.product-quantity {
  color: #666;
}

.product-subtotal {
  color: #333;
  font-weight: bold;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
}

.order-total {
  color: #666;
}

.total-price {
  color: #ff6b6b;
  font-size: 18px;
  font-weight: bold;
}

.order-actions {
  display: flex;
  gap: 10px;
}

.order-actions button {
  padding: 8px 16px;
  border: 1px solid #ddd;
  background-color: white;
  color: #666;
  border-radius: 4px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.order-actions button:hover {
  border-color: #667eea;
  color: #667eea;
}

.btn-pay {
  background-color: #667eea !important;
  color: white !important;
  border-color: #667eea !important;
}

.btn-pay:hover {
  background-color: #5a67d8 !important;
  color: white !important;
  border-color: #5a67d8 !important;
}

.btn-cancel:hover {
  border-color: #ff6b6b !important;
  color: #ff6b6b !important;
}

.btn-receipt:hover {
  border-color: #4caf50 !important;
  color: #4caf50 !important;
}

.btn-review:hover {
  border-color: #ff9800 !important;
  color: #ff9800 !important;
}

.pagination {
  display: flex;
  justify-content: center;
  gap: 10px;
  margin-top: 30px;
}

.page-btn {
  padding: 8px 16px;
  border: 1px solid #ddd;
  background-color: white;
  color: #666;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.page-btn:hover:not(:disabled) {
  border-color: #667eea;
  color: #667eea;
}

.page-btn.active {
  background-color: #667eea;
  color: white;
  border-color: #667eea;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .order-filters {
    flex-wrap: wrap;
    gap: 10px;
  }
  
  .filter-btn {
    padding: 8px 16px;
    font-size: 14px;
  }
  
  .filter-btn.active::after {
    bottom: -12px;
  }
  
  .order-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
    padding: 12px 15px;
  }
  
  .order-product {
    flex-direction: column;
    align-items: flex-start;
    padding: 12px 0;
  }
  
  .product-cover {
    width: 100%;
    max-width: 120px;
    height: 150px;
  }
  
  .order-footer {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
    padding: 15px;
  }
  
  .order-actions {
    width: 100%;
    justify-content: space-between;
    flex-wrap: wrap;
  }
  
  .order-actions button {
    flex: 1;
    margin: 5px;
    min-width: 100px;
  }
  
  .pagination {
    flex-wrap: wrap;
  }
  
  .page-btn {
    padding: 6px 12px;
    font-size: 14px;
  }
}
</style>