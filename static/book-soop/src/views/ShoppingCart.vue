<template>
  <div class="shopping-cart">
    <div class="cart-header">
  <h1>购物车</h1>
  <button class="btn-batch-delete" @click="batchDelete" :disabled="selectedCount === 0">批量删除</button>
</div>
    <div v-if="cartItems.length > 0">
      <table class="cart-table">
        <thead>
          <tr>
            <th><input type="checkbox" @change="toggleAllChecked" v-model="allChecked"> 全选</th>
            <th>商品信息</th>
            <th>单价</th>
            <th>数量</th>
            <th>小计</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in cartItems" :key="item.cartId">
            <td>
              <input type="checkbox" :checked="item.checked === 1" @change="updateChecked(item.cartId, $event.target.checked)">
            </td>
            <td>
              <div class="cart-item-info">
                <div class="item-cover">
                  <img v-if="item.coverImage" :src="getBookCoverPath(item.coverImage)" :alt="item.bookName" style="max-width: 100%; max-height: 100%;">
                  <span v-else>{{ item.bookName }}</span>
                </div>
                <div class="item-details">
                  <h3>{{ item.bookName }}</h3>
                  <p class="price">¥{{ item.price }}</p>
                </div>
              </div>
            </td>
            <td>¥{{ item.price }}</td>
            <td>
              <div class="quantity-control">
                <button @click="decreaseQuantity(item.cartId)" :disabled="item.quantity <= 1">-</button>
                <input type="number" v-model.number="item.quantity" @change="updateQuantity(item.cartId, item.quantity)" min="1">
                <button @click="increaseQuantity(item.cartId)">+</button>
              </div>
            </td>
            <td class="subtotal">¥{{ (item.price * item.quantity).toFixed(2) }}</td>
            <td>
              <button @click="removeItem(item.cartId)" class="btn-remove">删除</button>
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
          <div class="summary-grand-total">
            <span>总计：</span>
            <span class="grand-total">¥{{ grandTotal.toFixed(2) }}</span>
          </div>
          <div class="summary-selected">
            <span>已选择 {{ selectedCount }} 件商品</span>
            <span class="selected-price">¥{{ selectedTotalPrice.toFixed(2) }}</span>
          </div>
          <button @click="checkout" class="btn-checkout" :disabled="selectedCount === 0">去结算</button>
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
import { getBookCoverPath } from '../utils/image.js';
import cartAPI from '../api/cart.js';

export default {
  name: 'ShoppingCart',
  data() {
    return {
      cartItems: [],
      allChecked: false
    }
  },
  computed: {
    // 计算选中商品的数量
    selectedCount() {
      return this.cartItems.filter(item => item.checked === 1).length;
    },
    
    // 计算选中商品的总价格
    selectedTotalPrice() {
      return this.cartItems
        .filter(item => item.checked === 1)
        .reduce((total, item) => total + item.price * item.quantity, 0);
    },
    
    // 计算所有商品的总价格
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
    // 处理图书封面路径
    getBookCoverPath(coverPath) {
      return getBookCoverPath(coverPath);
    },
    
    // 加载购物车数据
    async loadCartItems() {
      try {
        const response = await cartAPI.getCartList();
        // 确保正确处理后端返回的数据结构
        this.cartItems = Array.isArray(response.data) ? response.data : [];
      } catch (error) {
        console.error('加载购物车数据失败:', error);
        this.cartItems = [];
      }
    },
    
    // 增加商品数量
    async increaseQuantity(cartId) {
      const item = this.cartItems.find(item => item.cartId === cartId);
      if (item) {
        const newQuantity = item.quantity + 1;
        try {
          await cartAPI.updateQuantity(cartId, newQuantity);
          item.quantity = newQuantity;
        } catch (error) {
          console.error('更新商品数量失败:', error);
        }
      }
    },
    
    // 减少商品数量
    async decreaseQuantity(cartId) {
      const item = this.cartItems.find(item => item.cartId === cartId);
      if (item && item.quantity > 1) {
        const newQuantity = item.quantity - 1;
        try {
          await cartAPI.updateQuantity(cartId, newQuantity);
          item.quantity = newQuantity;
        } catch (error) {
          console.error('更新商品数量失败:', error);
        }
      }
    },
    
    // 更新商品数量
    async updateQuantity(cartId, quantity) {
      const item = this.cartItems.find(item => item.cartId === cartId);
      if (item) {
        // 确保数量在有效范围内
        const newQuantity = Math.max(1, quantity);
        try {
          await cartAPI.updateQuantity(cartId, newQuantity);
          item.quantity = newQuantity;
        } catch (error) {
          console.error('更新商品数量失败:', error);
          // 如果更新失败，恢复原来的数量
          item.quantity = item.quantity;
        }
      }
    },
    
    // 更新商品选中状态
    async updateChecked(cartId, checked) {
      const item = this.cartItems.find(item => item.cartId === cartId);
      if (item) {
        try {
          await cartAPI.updateChecked(cartId, checked ? 1 : 0);
          item.checked = checked ? 1 : 0;
        } catch (error) {
          console.error('更新商品选中状态失败:', error);
          // 如果更新失败，恢复原来的状态
          item.checked = item.checked;
        }
      }
    },
    
    // 删除商品
    async removeItem(cartId) {
      if (confirm('确定要删除该商品吗？')) {
        try {
          await cartAPI.deleteCartItem(cartId);
          this.cartItems = this.cartItems.filter(item => item.cartId !== cartId);
        } catch (error) {
          console.error('删除商品失败:', error);
        }
      }
    },
    
    // 全选/取消全选
    async toggleAllChecked(event) {
      const checked = event.target.checked;
      const updatePromises = this.cartItems.map(item => 
        this.updateChecked(item.cartId, checked)
      );
      try {
        await Promise.all(updatePromises);
        // 更新本地状态
        this.cartItems.forEach(item => {
          item.checked = checked ? 1 : 0;
        });
      } catch (error) {
        console.error('批量更新选中状态失败:', error);
      }
    },
    
    // 批量删除
    async batchDelete() {
      if (this.selectedCount === 0) return;
      
      if (confirm(`确定要删除选中的 ${this.selectedCount} 件商品吗？`)) {
        try {
          // 获取选中的商品ID
          const selectedIds = this.cartItems
            .filter(item => item.checked === 1)
            .map(item => item.cartId);
          
          // 调用批量删除API
          await cartAPI.batchDeleteCartItems(selectedIds);
          
          // 从本地列表中移除
          this.cartItems = this.cartItems.filter(item => item.checked !== 1);
        } catch (error) {
          console.error('批量删除失败:', error);
        }
      }
    },
    
    // 结算
    checkout() {
      // 获取选中的购物车项ID
      const selectedCartIds = this.cartItems
        .filter(item => item.checked === 1)
        .map(item => item.cartId);
      
      // 将选中的购物车项ID存储到localStorage中
      localStorage.setItem('cartIdsForOrder', JSON.stringify(selectedCartIds));
      
      // 跳转到订单确认页面
      this.$router.push('/order/confirm');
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
  margin-bottom: 15px;
  padding-top: 15px;
  border-top: 2px solid #f0f0f0;
}

.summary-grand-total {
  display: flex;
  justify-content: space-between;
  font-size: 20px;
  font-weight: bold;
  margin-bottom: 20px;
  color: #ff6b6b;
}

.total-price,
.shipping-fee {
  color: #333;
}

.grand-total {
  color: #ff6b6b;
  font-size: 20px;
  font-weight: bold;
}

.summary-selected {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
  padding: 10px;
  background-color: #f8f9fa;
  border-radius: 4px;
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

.cart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.cart-header h1 {
  font-size: 24px;
  color: #333;
  margin: 0;
}

.btn-batch-delete {
  background-color: #ff4757;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.btn-batch-delete:hover:not(:disabled) {
  background-color: #ff2e43;
}

.btn-batch-delete:disabled {
  background-color: #ccc;
  cursor: not-allowed;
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