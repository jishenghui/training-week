<template>
  <div class="order-detail">
    <h1>订单详情</h1>
    <div v-if="order" class="order-container">
      <!-- 订单状态卡片 -->
      <div class="order-status-card">
        <div class="status-icon">
          {{ getStatusIcon(order.order_status) }}
        </div>
        <div class="status-info">
          <h2>{{ getStatusText(order.order_status) }}</h2>
          <p>订单编号：{{ order.order_no }}</p>
          <p>创建时间：{{ formatDate(order.create_time) }}</p>
        </div>
      </div>

      <!-- 收货地址 -->
      <div class="section">
        <h3>收货信息</h3>
        <div class="address-info" v-if="order.address">
          <span class="receiver">{{ order.address.receiver }}</span>
          <span class="phone">{{ order.address.phone }}</span>
          <div class="address">{{ order.address.full_address }}</div>
        </div>
        <div v-else>地址信息未获取</div>
      </div>

      <!-- 订单商品 -->
      <div class="section">
        <h3>商品信息</h3>
        <div class="order-items">
          <div 
            v-for="item in order.items" 
            :key="item.item_id || item.id"
            class="order-product"
          >
            <div class="product-cover">
              <img v-if="item.cover_image" :src="getBookCoverPath(item.cover_image)" :alt="item.book_name || item.title">
              <span v-else>{{ (item.book_name || item.title).charAt(0) }}</span>
            </div>
            <div class="product-info">
              <div class="product-title">{{ item.book_name || item.title }}</div>
              <div class="product-author">{{ item.author }}</div>
              <div class="product-price">¥{{ item.price }}</div>
            </div>
            <div class="product-quantity">×{{ item.quantity }}</div>
            <div class="product-subtotal">¥{{ (item.price * item.quantity).toFixed(2) }}</div>
          </div>
        </div>
      </div>

      <!-- 订单金额 -->
      <div class="section">
        <h3>订单金额</h3>
        <div class="order-amount">
          <div class="amount-item">
            <span>商品金额：</span>
            <span>¥{{ order.total_amount.toFixed(2) }}</span>
          </div>
          <div class="amount-item">
            <span>运费：</span>
            <span>¥{{ (order.freight || 0).toFixed(2) }}</span>
          </div>
          <div class="amount-total">
            <span>实付金额：</span>
            <span class="total-price">¥{{ (order.total_amount + (order.freight || 0)).toFixed(2) }}</span>
          </div>
        </div>
      </div>

      <!-- 订单操作 -->
      <div class="order-actions">
        <button 
          v-if="order.order_status === 0"
          @click="payOrder"
          class="btn-pay"
        >立即支付</button>
        <button 
          v-if="order.order_status === 0"
          @click="cancelOrder"
          class="btn-cancel"
        >取消订单</button>
        <button 
          v-if="order.order_status === 2"
          @click="confirmReceipt"
          class="btn-receipt"
        >确认收货</button>
        <button 
          v-if="order.order_status === 3"
          @click="reviewOrder"
          class="btn-review"
        >评价商品</button>
        <button 
          @click="goBack"
          class="btn-back"
        >返回订单列表</button>
      </div>
    </div>
    <div v-else class="loading">
      加载中...
    </div>
  </div>
</template>

<script>
import api from '../api/index.js';
import orderAPI from '../api/order.js';
import { getBookCoverPath } from '../utils/image.js';

export default {
  name: 'OrderDetail',
  props: {
    id: {
      type: String,
      required: true
    }
  },
  data() {
    return {
      order: null,
      loading: true
    }
  },
  created() {
    this.loadOrderDetail();
  },
  methods: {
    async loadOrderDetail() {
      try {
        const response = await orderAPI.getOrderDetail(parseInt(this.id));
        this.order = response.data;
        
        // 由于后端没有提供订单项数据，这里使用模拟数据
        if (!this.order.items) {
          this.order.items = [
            {
              id: 1,
              book_name: 'JavaScript高级程序设计',
              author: 'Matt Frisbie',
              price: 129.00,
              quantity: 1,
              cover_image: '../images/book_default.png'
            }
          ];
        }
        
        // 模拟地址数据
        if (!this.order.address) {
          this.order.address = {
            receiver: '张三',
            phone: '13800138000',
            full_address: '北京市海淀区中关村南大街5号'
          };
        }
      } catch (error) {
        console.error('获取订单详情失败:', error);
        // 使用模拟数据
        this.order = {
          order_id: parseInt(this.id),
          order_no: 'SO202406010001',
          order_status: 0,
          total_amount: 129.00,
          freight: 0,
          create_time: new Date(),
          items: [
            {
              id: 1,
              book_name: 'JavaScript高级程序设计',
              author: 'Matt Frisbie',
              price: 129.00,
              quantity: 1,
              cover_image: '../images/book_default.png'
            }
          ],
          address: {
            receiver: '张三',
            phone: '13800138000',
            full_address: '北京市海淀区中关村南大街5号'
          }
        };
      } finally {
        this.loading = false;
      }
    },

    // 处理图书封面路径
    getBookCoverPath(coverPath) {
      return getBookCoverPath(coverPath);
    },
    
    formatDate(date) {
      if (!date) return '';
      const d = new Date(date);
      return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`;
    },
    
    getStatusText(status) {
      const statusMap = {
        0: '待付款',
        1: '待发货',
        2: '待收货',
        3: '已完成',
        4: '已取消'
      };
      return statusMap[status] || '未知状态';
    },
    
    getStatusIcon(status) {
      const iconMap = {
        0: '⏰',
        1: '📦',
        2: '🚚',
        3: '✅',
        4: '❌'
      };
      return iconMap[status] || '❓';
    },
    
    async payOrder() {
      try {
        await orderAPI.payOrder(this.order.order_id, { pay_type: 1 });
        alert('支付成功');
        this.loadOrderDetail();
      } catch (error) {
        alert('支付失败，请重试');
      }
    },
    
    async cancelOrder() {
      if (confirm('确定要取消此订单吗？')) {
        try {
          await orderAPI.cancelOrder(this.order.order_id);
          alert('订单已取消');
          this.loadOrderDetail();
        } catch (error) {
          alert('取消订单失败，请重试');
        }
      }
    },
    
    async confirmReceipt() {
      if (confirm('确认已收到商品吗？')) {
        try {
          await orderAPI.confirmReceipt(this.order.order_id);
          alert('确认收货成功');
          this.loadOrderDetail();
        } catch (error) {
          alert('确认收货失败，请重试');
        }
      }
    },
    
    reviewOrder() {
      alert('评价功能开发中...');
    },
    
    goBack() {
      this.$router.push('/orders');
    }
  }
}
</script>

<style scoped>
.order-detail {
  padding: 20px;
}

.order-container {
  background-color: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.order-status-card {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 30px;
  background-color: #f8f9fa;
  border-bottom: 1px solid #e0e0e0;
}

.status-icon {
  font-size: 64px;
}

.status-info h2 {
  margin: 0 0 10px 0;
  color: #333;
}

.status-info p {
  margin: 5px 0;
  color: #666;
}

.section {
  padding: 20px 30px;
  border-bottom: 1px solid #e0e0e0;
}

.section h3 {
  margin: 0 0 20px 0;
  color: #333;
  font-size: 18px;
}

.address-info {
  line-height: 1.6;
}

.receiver {
  font-weight: bold;
  margin-right: 20px;
}

.phone {
  color: #666;
  margin-right: 20px;
}

.address {
  margin-top: 10px;
  color: #666;
}

.order-product {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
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
  overflow: hidden;
}

.product-cover img {
  max-width: 100%;
  max-height: 100%;
}

.product-info {
  flex: 1;
}

.product-title {
  font-weight: bold;
  margin-bottom: 5px;
}

.product-author {
  color: #666;
  font-size: 14px;
  margin-bottom: 5px;
}

.product-price {
  color: #ff6b6b;
  font-weight: bold;
}

.product-quantity {
  color: #666;
  margin-right: 40px;
}

.product-subtotal {
  font-weight: bold;
  color: #333;
}

.order-amount {
  text-align: right;
}

.amount-item {
  margin-bottom: 10px;
  color: #666;
}

.amount-total {
  margin-top: 20px;
  font-size: 18px;
}

.total-price {
  color: #ff6b6b;
  font-weight: bold;
  font-size: 20px;
}

.order-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding: 20px 30px;
}

.btn-pay, .btn-cancel, .btn-receipt, .btn-review, .btn-back {
  padding: 8px 20px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.btn-pay {
  background-color: #ff6b6b;
  color: white;
}

.btn-pay:hover {
  background-color: #ff5252;
}

.btn-cancel {
  background-color: #f0f0f0;
  color: #666;
}

.btn-cancel:hover {
  background-color: #e0e0e0;
}

.btn-receipt, .btn-review {
  background-color: #4ecdc4;
  color: white;
}

.btn-receipt:hover, .btn-review:hover {
  background-color: #45b7aa;
}

.btn-back {
  background-color: #f0f0f0;
  color: #666;
}

.btn-back:hover {
  background-color: #e0e0e0;
}

.loading {
  text-align: center;
  padding: 50px;
  color: #666;
}
</style>