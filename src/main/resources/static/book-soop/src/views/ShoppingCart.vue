<template>
  <div class="shopping-cart">
    <h1>购物车</h1>
    <div v-if="cartItems.length > 0">
      <table class="cart-table">
        <thead>
          <tr>
            <th>商品信息</th>
            <th>单价</th>
            <th>数量</th>
            <th>小计</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in cartItems" :key="item.id">
            <td>
              <div class="cart-item-info">
                <div class="item-cover">{{ item.title }}</div>
                <div class="item-details">
                  <h3>{{ item.title }}</h3>
                  <p class="author">{{ item.author }}</p>
                </div>
              </div>
            </td>
            <td>
              <span class="price">¥{{ item.price }}</span>
            </td>
            <td>
              <div class="quantity-control">
                <button @click="decreaseQuantity(item.id)" :disabled="item.quantity <= 1">-</button>
                <input type="number" v-model.number="item.quantity" min="1"
                  @change="updateQuantity(item.id, item.quantity)">
                <button @click="increaseQuantity(item.id)" :disabled="item.quantity >= item.stock">+</button>
              </div>
            </td>
            <td>
              <span class="subtotal">¥{{ (item.price * item.quantity).toFixed(2) }}</span>
            </td>
            <td>
              <button @click="removeItem(item.id)" class="btn-remove">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div class="cart-summary">
        <div class="summary-content">
          <div class="summary-item">
            <span>商品总价：</span>
            <span class="total-price">¥{{ totalPrice.toFixed(2) }}</span>
          </div>
          <div class="summary-item">
            <span>运费：</span>
            <span class="shipping-fee">¥{{ shippingFee.toFixed(2) }}</span>
          </div>
          <div class="summary-total">
            <span>合计：</span>
            <span class="grand-total">¥{{ grandTotal.toFixed(2) }}</span>
          </div>
          <button @click="checkout" class="btn-checkout">去结算</button>
        </div>
      </div>
    </div>
    <div v-else class="empty-cart">
      <h3>购物车是空的</h3>
      <p>快去挑选心仪的图书吧！</p>
      <router-link to="/books" class="btn-go-shopping">去购物</router-link>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ShoppingCart',
  data() {
    return {
      cartItems: [
        { id: 1, title: 'JavaScript高级程序设计', author: 'Matt Frisbie', price: 129.00, quantity: 1, stock: 100 },
        { id: 2, title: 'Vue.js设计与实现', author: '霍春阳', price: 99.00, quantity: 2, stock: 50 }
      ]
    }
  },
  computed: {
    totalPrice() {
      return this.cartItems.reduce((sum, item) => sum + (item.price * item.quantity), 0);
    },
    shippingFee() {
      // 满100包邮
      return this.totalPrice >= 100 ? 0 : 10;
    },
    grandTotal() {
      return this.totalPrice + this.shippingFee;
    }
  },
  methods: {
    increaseQuantity(id) {
      const item = this.cartItems.find(item => item.id === id);
      if (item && item.quantity < item.stock) {
        item.quantity++;
      }
    },
    decreaseQuantity(id) {
      const item = this.cartItems.find(item => item.id === id);
      if (item && item.quantity > 1) {
        item.quantity--;
      }
    },
    updateQuantity(id, quantity) {
      const item = this.cartItems.find(item => item.id === id);
      if (item) {
        // 确保数量在有效范围内
        item.quantity = Math.max(1, Math.min(quantity, item.stock));
      }
    },
    removeItem(id) {
      if (confirm('确定要删除该商品吗？')) {
        this.cartItems = this.cartItems.filter(item => item.id !== id);
      }
    },
    checkout() {
      // 结算逻辑
      this.$router.push('/order/confirm');
    },
    loadCartItems() {
      // 这里将来会从 localStorage 或 API 获取购物车数据
    }
  },
  mounted() {
    this.loadCartItems();
  }
}
</script>

<style scoped>
.shopping-cart {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

h1 {
  color: #333;
  margin-bottom: 30px;
}

.cart-table {
  width: 100%;
  border-collapse: collapse;
  background-color: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  margin-bottom: 30px;
}

.cart-table th,
.cart-table td {
  padding: 15px;
  text-align: left;
  border-bottom: 1px solid #e0e0e0;
}

.cart-table th {
  background-color: #f8f9fa;
  font-weight: bold;
  color: #333;
}

.cart-item-info {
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

.item-details h3 {
  margin: 0 0 5px 0;
  font-size: 16px;
  color: #333;
}

.author {
  margin: 0;
  font-size: 14px;
  color: #666;
}

.price {
  color: #666;
  font-weight: 500;
}

.quantity-control {
  display: flex;
  align-items: center;
  gap: 10px;
}

.quantity-control button {
  width: 30px;
  height: 30px;
  border: 1px solid #ddd;
  background-color: white;
  cursor: pointer;
  font-size: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
}

.quantity-control button:disabled {
  background-color: #f5f5f5;
  cursor: not-allowed;
  color: #ccc;
}

.quantity-control input {
  width: 60px;
  height: 30px;
  text-align: center;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.subtotal {
  color: #ff6b6b;
  font-weight: bold;
}

.btn-remove {
  padding: 8px 16px;
  background-color: #ff6b6b;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.btn-remove:hover {
  background-color: #ff5252;
}

.cart-summary {
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  max-width: 400px;
  margin-left: auto;
}

.summary-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15px;
  color: #666;
}

.summary-total {
  display: flex;
  justify-content: space-between;
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 20px;
  padding-top: 15px;
  border-top: 2px solid #f0f0f0;
}

.total-price,
.shipping-fee {
  color: #333;
}

.grand-total {
  color: #ff6b6b;
  font-size: 20px;
}

.btn-checkout {
  width: 100%;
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

.btn-checkout:hover {
  background-color: #5a67d8;
}

.empty-cart {
  text-align: center;
  padding: 60px 20px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.empty-icon {
  width: 120px;
  height: 120px;
  margin-bottom: 20px;
  opacity: 0.5;
}

.empty-cart h3 {
  color: #333;
  margin-bottom: 10px;
}

.empty-cart p {
  color: #666;
  margin-bottom: 20px;
}

.btn-go-shopping {
  display: inline-block;
  padding: 12px 30px;
  background-color: #667eea;
  color: white;
  text-decoration: none;
  border-radius: 4px;
  font-weight: bold;
  transition: background-color 0.3s ease;
}

.btn-go-shopping:hover {
  background-color: #5a67d8;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .cart-table {
    display: block;
    overflow-x: auto;
  }

  .cart-summary {
    max-width: 100%;
    margin-left: 0;
  }
}
</style>