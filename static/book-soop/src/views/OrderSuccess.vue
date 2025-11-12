<template>
  <div class="order-success">
    <div class="success-container">
      <div class="success-icon">✓</div>
      <h1>订单支付成功</h1>
      <p class="success-message">您的订单已成功支付，我们会尽快为您发货。</p>
      
      <div class="order-info">
        <div class="info-item">
          <span class="label">订单编号：</span>
          <span class="value">{{ orderInfo.orderNo }}</span>
        </div>
        <div class="info-item">
          <span class="label">支付金额：</span>
          <span class="value">¥{{ orderInfo.totalAmount }}</span>
        </div>
        <div class="info-item">
          <span class="label">支付时间：</span>
          <span class="value">{{ orderInfo.payTime }}</span>
        </div>
      </div>
      
      <div class="success-actions">
        <button @click="viewOrderDetail" class="btn-view-order">查看订单详情</button>
        <button @click="continueShopping" class="btn-continue">继续购物</button>
      </div>
    </div>
  </div>
</template>

<script>
import orderAPI from '../api/order.js';

export default {
  name: 'OrderSuccess',
  data() {
    return {
      orderInfo: {
        orderId: 0,
        orderNo: '',
        totalAmount: 0,
        payTime: ''
      }
    }
  },
  methods: {
    viewOrderDetail() {
      this.$router.push(`/order/${this.orderInfo.orderId}`);
    },
    
    continueShopping() {
      this.$router.push('/');
    },
    
    async loadOrderInfo(orderId) {
      try {
        const response = await orderAPI.getOrderDetail(orderId);
        if (response.code === 200) {
          const order = response.data;
          this.orderInfo = {
            orderId: order.id,
            orderNo: order.orderNo,
            totalAmount: order.totalAmount,
            payTime: order.payTime || new Date().toLocaleString()
          };
        } else {
          this.$message.error(response.message || '获取订单信息失败');
        }
      } catch (error) {
        console.error('获取订单信息失败:', error);
        this.$message.error('获取订单信息失败，请重试');
      }
    }
  },
  
  async mounted() {
    // 从路由参数中获取订单信息
    const orderId = this.$route.params.orderId;
    if (orderId) {
      // 调用API获取订单详情
      await this.loadOrderInfo(orderId);
    }
  }
}
</script>

<style scoped>
.order-success {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 60vh;
  padding: 20px;
}

.success-container {
  text-align: center;
  max-width: 500px;
  width: 100%;
  padding: 40px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.success-icon {
  width: 80px;
  height: 80px;
  background-color: #4caf50;
  color: white;
  font-size: 48px;
  font-weight: bold;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
}

h1 {
  color: #333;
  margin-bottom: 15px;
}

.success-message {
  color: #666;
  font-size: 18px;
  margin-bottom: 30px;
}

.order-info {
  background-color: #f8f9fa;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 30px;
  text-align: left;
}

.info-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid #eee;
}

.info-item:last-child {
  border-bottom: none;
}

.label {
  color: #666;
}

.value {
  font-weight: 500;
  color: #333;
}

.success-actions {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.btn-view-order,
.btn-continue {
  padding: 12px 20px;
  border: none;
  border-radius: 4px;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.btn-view-order {
  background-color: #667eea;
  color: white;
}

.btn-view-order:hover {
  background-color: #5a67d8;
}

.btn-continue {
  background-color: #f1f1f1;
  color: #333;
}

.btn-continue:hover {
  background-color: #e0e0e0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .success-container {
    padding: 20px;
  }
  
  .info-item {
    flex-direction: column;
    gap: 5px;
  }
  
  .success-actions {
    gap: 10px;
  }
}
</style>