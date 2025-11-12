<template>
  <div class="order-confirm">
    <h1>确认订单</h1>
    <div class="order-steps">
      <div class="step active">确认订单信息</div>
      <div class="step-line active"></div>
      <div class="step">支付订单</div>
      <div class="step-line"></div>
      <div class="step">完成订单</div>
    </div>
    <div class="order-content">
      <!-- 收货地址 -->
      <div class="section">
        <h2>收货地址</h2>
        <div class="address-select">
          <div 
            v-for="(address, index) in addresses" 
            :key="address.addressId"
            class="address-item"
            :class="{ active: selectedAddress === address.addressId }"
            @click="selectedAddress = address.addressId"
          >
            <div class="address-info">
              <div class="address-header">
                <span class="recipient">{{ address.receiver }}</span>
                <span class="phone">{{ address.phone }}</span>
                <span v-if="address.isDefault" class="default-tag">默认</span>
              </div>
              <p class="address-detail">{{ address.fullAddress }}</p>
            </div>
          </div>
          <div class="add-address">
            <button @click="showAddAddress = true" class="btn-add-address">+ 添加新地址</button>
          </div>
        </div>
      </div>
      <!-- 商品信息 -->
      <div class="section">
        <h2>商品信息</h2>
        <table class="order-items-table">
          <thead>
            <tr>
              <th>商品</th>
              <th>单价</th>
              <th>数量</th>
              <th>小计</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in orderItems" :key="item.id">
              <td>
                <div class="order-item-info">
                  <div class="item-cover">
                    <img v-if="item.coverImage" :src="getBookCoverPath(item.coverImage)" :alt="item.title" style="max-width: 100%; max-height: 100%;">
                    <span v-else>{{ item.title }}</span>
                  </div>
                  <div class="item-details">
                    <p class="item-title">{{ item.title }}</p>
                    <p class="item-author">{{ item.author }}</p>
                  </div>
                </div>
              </td>
              <td>¥{{ item.price }}</td>
              <td>{{ item.quantity }}</td>
              <td>¥{{ (item.price * item.quantity).toFixed(2) }}</td>
            </tr>
          </tbody>
        </table>
      </div>
      <!-- 配送方式 -->
      <div class="section">
        <h2>配送方式</h2>
        <div class="delivery-options">
          <div 
            v-for="delivery in deliveryOptions" 
            :key="delivery.id"
            class="delivery-option"
            :class="{ active: selectedDelivery === delivery.id }"
            @click="selectedDelivery = delivery.id"
          >
            <div class="delivery-info">
              <span class="delivery-name">{{ delivery.name }}</span>
              <span class="delivery-fee">运费：¥{{ delivery.fee }}</span>
              <span class="delivery-time">预计送达：{{ delivery.time }}</span>
            </div>
          </div>
        </div>
      </div>
      <!-- 支付方式 -->
      <div class="section">
        <h2>支付方式</h2>
        <div class="payment-options">
          <div 
            v-for="payment in paymentOptions" 
            :key="payment.id"
            class="payment-option"
            :class="{ active: selectedPayment === payment.id }"
            @click="selectedPayment = payment.id"
          >
            <div class="payment-info">
              <span class="payment-name">{{ payment.name }}</span>
              <span class="payment-icon">{{ payment.icon }}</span>
            </div>
          </div>
        </div>
      </div>
      <!-- 订单备注 -->
      <div class="section">
        <h2>订单备注</h2>
        <textarea 
          v-model="orderRemark" 
          placeholder="选填，请输入订单备注信息"
          class="remark-textarea"
        ></textarea>
      </div>
      <!-- 订单总价 --<div class="section">-->
        <h2>订单总价</h2>
        <div class="order-summary">
          <div class="summary-item">
            <span>商品总价：</span>
            <span>¥{{ totalPrice.toFixed(2) }}</span>
          </div>
          <div class="summary-item">
            <span>运费：</span>
            <span>¥{{ shippingFee.toFixed(2) }}</span>
          </div>
          <div class="summary-total">
            <span>实付金额：</span>
            <span class="total-amount">¥{{ grandTotal.toFixed(2) }}</span>
          </div>
          <button @click="submitOrder" class="btn-submit-order">提交订单</button>
        </div>
      </div>

  </div>
</template>

<script>
import { getBookCoverPath } from '../utils/image.js';
import userAPI from '../api/user.js';
import orderAPI from '../api/order.js';
import cartAPI from '../api/cart.js';
import addressAPI from '../api/address.js';

export default {
  name: 'OrderConfirm',
  data() {
    return {
      selectedAddress: null,
      selectedDelivery: 1,
      selectedPayment: 1,
      orderRemark: '',
      showAddAddress: false,
      addresses: [],
      deliveryOptions: [
        { id: 1, name: '快递配送', fee: 0, time: '2-3天' },
        { id: 2, name: '加急配送', fee: 20, time: '1天内' }
      ],
      paymentOptions: [
        { id: 1, name: '支付宝', icon: '💳' },
        { id: 2, name: '微信支付', icon: '💚' },
        { id: 3, name: '银行卡支付', icon: '🏦' }
      ],
      orderItems: [],
      cartIds: [] // 用于存储购物车ID
    }
  },
  computed: {
    totalPrice() {
      return this.orderItems.reduce((sum, item) => sum + (item.price * item.quantity), 0);
    },
    shippingFee() {
      const selectedDelivery = this.deliveryOptions.find(d => d.id === this.selectedDelivery);
      return selectedDelivery ? selectedDelivery.fee : 0;
    },
    grandTotal() {
      return this.totalPrice + this.shippingFee;
    }
  },
  methods: {
    // 处理图书封面路径
    getBookCoverPath(coverPath) {
      return getBookCoverPath(coverPath);
    },
    
    // 加载用户地址
    async loadUserAddresses() {
      try {
        const response = await addressAPI.getAddressList();
        if (response.code === 200) {
          this.addresses = response.data || [];
          // 设置默认地址
          const defaultAddress = this.addresses.find(address => address.isDefault);
          if (defaultAddress) {
            this.selectedAddress = defaultAddress.addressId;
          } else if (this.addresses.length > 0) {
            this.selectedAddress = this.addresses[0].addressId;
          }
        }
      } catch (error) {
        console.error('加载用户地址失败:', error);
      }
    },
    
    // 加载订单项（从购物车或直接购买）
    async loadOrderItems() {
      try {
        // 检查是否是从商品详情页直接购买
        const bookId = this.$route.query.bookId;
        const quantity = this.$route.query.quantity;
        
        if (bookId && quantity) {
          // 直接购买的情况
          // 导入bookAPI模块
          const bookAPI = await import('../api/book.js').then(module => module.default);
          const bookResponse = await bookAPI.getBookDetail(bookId);
          if (bookResponse.code === 200) {
            const book = bookResponse.data;
            this.orderItems = [{
              bookId: book.bookId,
              title: book.bookName,
              author: '', // BookVO中没有author字段，或者需要从其他地方获取
              coverImage: book.coverImage,
              price: book.price,
              quantity: parseInt(quantity)
            }];
          }
        } else {
          // 从购物车购买的情况
          const cartIdsStr = localStorage.getItem('cartIdsForOrder');
          if (cartIdsStr) {
            this.cartIds = JSON.parse(cartIdsStr);
            // 调用API获取购物车项详情
            const response = await cartAPI.getCartItemsByIds(this.cartIds);
            if (response.code === 200) {
              this.orderItems = response.data.map(item => ({
                bookId: item.bookId,
                title: item.bookName,
                author: '', // CartVO中没有author字段
                coverImage: item.coverImage,
                price: item.price,
                quantity: item.quantity
              }));
            }
          }
        }
      } catch (error) {
        console.error('加载订单项失败:', error);
      }
    },
    
    submitOrder() {
      // 提交订单逻辑
      if (!this.selectedAddress) {
        alert('请选择收货地址');
        return;
      }
      
      // 检查是否是从商品详情页直接购买
      const bookId = this.$route.query.bookId;
      const quantity = this.$route.query.quantity;
      
      let orderData;
      if (bookId && quantity) {
        // 直接购买的情况，构造包含商品信息的订单数据
        // 确保orderItems中有数据
        if (this.orderItems && this.orderItems.length > 0) {
          orderData = {
            addressId: this.selectedAddress,
            items: [{
              bookId: this.orderItems[0].bookId,
              quantity: this.orderItems[0].quantity
            }],
            payType: this.selectedPayment
          };
        } else {
          alert('订单商品信息不完整');
          return;
        }
      } else {
        // 从购物车购买的情况
        orderData = {
          addressId: this.selectedAddress,
          cartIds: this.cartIds,
          payType: this.selectedPayment
        };
      }
      
      console.log('订单数据:', orderData);
      
      // 调用API创建订单
      orderAPI.createOrder(orderData)
        .then(response => {
          if (response.code === 200) {
            // 检查返回的订单ID是否有效
            const orderId = response.data;
            if (!orderId) {
              alert('订单提交失败：未返回有效的订单ID');
              return;
            }
            
            // 清除购物车中的商品（仅当从购物车购买时）
            if (!bookId || !quantity) {
              // 从购物车购买的情况
              if (this.cartIds && this.cartIds.length > 0) {
                cartAPI.batchDeleteCartItems(this.cartIds);
              }
            }
            
            // 跳转到订单支付页
            this.$router.push(`/order/payment?orderId=${orderId}`);
          } else {
            alert('订单提交失败：' + response.message);
          }
        })
        .catch(error => {
          console.error('订单提交失败:', error);
          alert('订单提交失败，请稍后重试');
        });
    }
  },
  mounted() {
    // 检查是否登录（与路由守卫保持一致）
    const isLoggedIn = localStorage.getItem('bookUser') || localStorage.getItem('isLoggedIn') === 'true';
    if (!isLoggedIn) {
      this.$router.push('/login');
    }
    
    // 加载用户地址和订单项
    this.loadUserAddresses();
    this.loadOrderItems();
  }
}
</script>

<style scoped>
.order-confirm {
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

.order-content {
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

.address-select {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.address-item {
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  padding: 15px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.address-item:hover,
.address-item.active {
  border-color: #667eea;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.2);
}

.address-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 10px;
}

.recipient {
  font-weight: bold;
  color: #333;
}

.phone {
  color: #666;
}

.default-tag {
  background-color: #667eea;
  color: white;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.address-detail {
  color: #666;
  line-height: 1.6;
}

.btn-add-address {
  width: 100%;
  padding: 15px;
  border: 2px dashed #ddd;
  background-color: #f8f9fa;
  color: #666;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-add-address:hover {
  border-color: #667eea;
  color: #667eea;
}

.order-items-table {
  width: 100%;
  border-collapse: collapse;
}

.order-items-table th,
.order-items-table td {
  padding: 15px;
  text-align: left;
  border-bottom: 1px solid #e0e0e0;
}

.order-items-table th {
  background-color: #f8f9fa;
  font-weight: bold;
  color: #333;
}

.order-item-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.item-cover {
  width: 60px;
  height: 80px;
  background-color: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 10px;
  text-align: center;
  font-size: 12px;
}

.item-details {
  flex: 1;
}

.item-title {
  margin: 0 0 5px 0;
  color: #333;
  font-weight: 500;
}

.item-author {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.delivery-options,
.payment-options {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.delivery-option,
.payment-option {
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  padding: 15px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.delivery-option:hover,
.delivery-option.active,
.payment-option:hover,
.payment-option.active {
  border-color: #667eea;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.2);
}

.delivery-info,
.payment-info {
  display: flex;
  align-items: center;
  gap: 20px;
}

.delivery-name,
.payment-name {
  font-weight: 500;
  color: #333;
}

.delivery-fee,
.delivery-time {
  color: #666;
  font-size: 14px;
}

.payment-icon {
  margin-left: auto;
  font-size: 24px;
}

.remark-textarea {
  width: 100%;
  min-height: 100px;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  resize: vertical;
  font-family: inherit;
  font-size: 16px;
}

.remark-textarea:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.2);
}

.order-summary {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.summary-item {
  display: flex;
  justify-content: space-between;
  color: #666;
}

.summary-total {
  display: flex;
  justify-content: space-between;
  font-size: 18px;
  font-weight: bold;
  padding-top: 15px;
  border-top: 2px solid #f0f0f0;
}

.total-amount {
  color: #ff6b6b;
  font-size: 24px;
}

.btn-submit-order {
  width: 100%;
  max-width: 300px;
  padding: 15px;
  background-color: #667eea;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 18px;
  font-weight: bold;
  cursor: pointer;
  transition: background-color 0.3s ease;
  align-self: flex-end;
  margin-top: 20px;
}

.btn-submit-order:hover {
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
  
  .order-items-table {
    display: block;
    overflow-x: auto;
  }
  
  .delivery-info,
  .payment-info {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .payment-icon {
    margin-left: 0;
  }
  
  .btn-submit-order {
    max-width: 100%;
  }
}
</style>