<template>
  <div class="order-payment">
    <h1>订单支付</h1>
    <div class="order-steps">
      <div class="step">确认订单信息</div>
      <div class="step-line"></div>
      <div class="step active">支付订单</div>
      <div class="step-line active"></div>
      <div class="step">完成订单</div>
    </div>
    <div class="payment-content">
      <div class="section">
        <h2>订单信息</h2>
        <div class="order-info">
          <div class="info-item">
            <span class="label">订单编号：</span>
            <span class="value">{{ orderInfo.orderNo }}</span>
          </div>
          <div class="info-item">
            <span class="label">下单时间：</span>
            <span class="value">{{ orderInfo.createTime }}</span>
          </div>
          <div class="info-item">
            <span class="label">收货人：</span>
            <span class="value">{{ orderInfo.receiver }}</span>
          </div>
          <div class="info-item">
            <span class="label">收货地址：</span>
            <span class="value">{{ orderInfo.address }}</span>
          </div>
        </div>
      </div>
      
      <div class="section">
        <h2>支付金额</h2>
        <div class="payment-amount">
          <div class="amount-label">应付金额：</div>
          <div class="amount-value">¥{{ orderInfo.totalAmount }}</div>
        </div>
      </div>
      
      <div class="section">
        <h2>支付方式</h2>
        <div class="payment-methods">
          <div 
            v-for="method in paymentMethods" 
            :key="method.id"
            class="payment-method"
            :class="{ active: selectedMethod === method.id }"
            @click="selectedMethod = method.id"
          >
            <div class="method-icon">{{ method.icon }}</div>
            <div class="method-name">{{ method.name }}</div>
          </div>
        </div>
      </div>
      
      <div class="payment-actions">
        <button @click="goBack" class="btn-back">返回上一页</button>
        <button @click="confirmPayment" class="btn-pay">确认支付</button>
      </div>
    </div>
  </div>
</template>

<script>
import orderAPI from '../api/order.js';

export default {
  name: 'OrderPayment',
  data() {
    return {
      selectedMethod: 1,
      orderInfo: {
        orderId: 0,
        orderNo: '',
        createTime: '',
        receiver: '',
        address: '',
        totalAmount: 0
      },
      paymentMethods: [
        { id: 1, name: '支付宝', icon: '💳' },
        { id: 2, name: '微信支付', icon: '💚' },
        { id: 3, name: '银行卡支付', icon: '🏦' }
      ]
    }
  },
  methods: {
    goBack() {
      this.$router.go(-1);
    },
    
    async confirmPayment() {
      try {
        // 调用API确认支付
        const response = await orderAPI.payOrder(this.orderInfo.orderId, {
          paymentMethod: this.selectedMethod
        });
        
        if (response.code === 200) {
          this.$message.success('支付成功');
          // 跳转到订单完成页
          this.$router.push(`/order/success/${this.orderInfo.orderId}`);
        } else {
          this.$message.error(response.message || '支付失败');
        }
      } catch (error) {
        console.error('支付失败:', error);
        this.$message.error('支付失败，请重试');
      }
    }
  },
  
  async mounted() {
    // 从路由参数中获取订单ID
    const orderId = this.$route.query.orderId;
    // 检查orderId是否有效
    if (orderId && orderId !== 'undefined' && !isNaN(orderId)) {
      // 调用API获取订单详情
      await this.loadOrderInfo(orderId);
    } else {
      // 如果没有有效的订单ID，返回订单确认页
      this.$message.error('订单ID无效');
      this.$router.push('/order/confirm');
    }
  },
  
  methods: {
    goBack() {
      this.$router.go(-1);
    },
    
    async loadOrderInfo(orderId) {
      try {
        // 检查orderId是否有效
        if (!orderId || orderId === 'undefined' || isNaN(orderId)) {
          this.$message.error('订单ID无效');
          this.$router.push('/order/confirm');
          return;
        }
        
        const response = await orderAPI.getOrderDetail(orderId);
        if (response.code === 200) {
          const order = response.data;
          this.orderInfo = {
            orderId: orderId, // 使用传入的orderId而不是order.id
            orderNo: order.orderNo,
            createTime: order.createTime,
            receiver: order.receiverName,
            address: `${order.province}${order.city}${order.district}${order.address}`,
            totalAmount: order.totalAmount
          };
        } else {
          this.$message.error(response.message || '获取订单信息失败');
          // 获取失败则返回订单确认页
          this.$router.push('/order/confirm');
        }
      } catch (error) {
        console.error('获取订单信息失败:', error);
        this.$message.error('获取订单信息失败，请重试');
        // 获取失败则返回订单确认页
        this.$router.push('/order/confirm');
      }
    },
    
    async confirmPayment() {
      try {
        // 调用API确认支付
        const response = await orderAPI.payOrder(this.orderInfo.orderId, {
          paymentMethod: this.selectedMethod
        });
        
        if (response.code === 200) {
          this.$message.success('支付成功');
          // 跳转到订单完成页
          this.$router.push(`/order/success/${this.orderInfo.orderId}`);
        } else {
          this.$message.error(response.message || '支付失败');
        }
      } catch (error) {
        console.error('支付失败:', error);
        this.$message.error('支付失败，请重试');
      }
    }
  }
}
</script>

<style scoped>
.order-payment {
  padding: 20px;
}

h1 {
  color: #333;
  margin-bottom: 30px;
}

.order-steps {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 40px;
  gap: 20px;
}

.step {
  width: 150px;
  padding: 10px;
  text-align: center;
  border-radius: 4px;
  background-color: #f5f5f5;
  color: #666;
  font-weight: 500;
}

.step.active {
  background-color: #667eea;
  color: white;
}

.step-line {
  width: 50px;
  height: 3px;
  background-color: #f5f5f5;
}

.step-line.active {
  background-color: #667eea;
}

.payment-content {
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.section {
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.section h2 {
  color: #333;
  margin-bottom: 20px;
  font-size: 20px;
}

.order-info {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 15px;
}

.info-item {
  display: flex;
  padding: 8px 0;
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

.payment-amount {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 30px;
  background-color: #f8f9fa;
  border-radius: 8px;
}

.amount-label {
  font-size: 18px;
  color: #666;
  margin-bottom: 10px;
}

.amount-value {
  font-size: 32px;
  font-weight: bold;
  color: #ff6b6b;
}

.payment-methods {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

.payment-method {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 150px;
  height: 100px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.payment-method:hover,
.payment-method.active {
  border-color: #667eea;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.2);
}

.method-icon {
  font-size: 32px;
  margin-bottom: 10px;
}

.method-name {
  font-weight: 500;
  color: #333;
}

.payment-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 20px;
}

.btn-back,
.btn-pay {
  padding: 12px 30px;
  border: none;
  border-radius: 4px;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.btn-back {
  background-color: #f1f1f1;
  color: #333;
}

.btn-back:hover {
  background-color: #e0e0e0;
}

.btn-pay {
  background-color: #667eea;
  color: white;
}

.btn-pay:hover {
  background-color: #5a67d8;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .order-steps {
    flex-wrap: wrap;
  }
  
  .step {
    width: 100px;
  }
  
  .step-line {
    width: 30px;
  }
  
  .order-info {
    grid-template-columns: 1fr;
  }
  
  .payment-methods {
    justify-content: center;
  }
  
  .payment-actions {
    flex-direction: column;
    align-items: center;
  }
  
  .btn-back,
  .btn-pay {
    width: 100%;
    max-width: 300px;
  }
}
</style>