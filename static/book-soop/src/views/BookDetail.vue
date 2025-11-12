<template>
  <div class="book-detail">
    <div v-if="book">
      <div class="book-content">
          <div class="book-cover-large">
            <img v-if="book.coverImage" :src="getBookCoverPath(book.coverImage)" :alt="book.bookName" style="max-width: 100%; max-height: 100%;">
            <span v-else>{{ book.bookName }}</span>
          </div>
          <div class="book-info-detail">
            <h1>{{ book.bookName }}</h1>
            <p class="author">作者：{{ book.author }}</p>
            <p class="category">分类：{{ categoryName }}</p>
            <p class="price-large">¥{{ book.price }}</p>
            <p class="stock">库存：{{ book.stock }} 本</p>
          <div class="action-buttons">
            <button @click="addToCart" :disabled="book.stock <= 0" class="btn-add-to-cart">
              {{ book.stock <= 0 ? '缺货' : '加入购物车' }}
            </button>
            <button @click="buyNow" :disabled="book.stock <= 0" class="btn-buy-now">
              {{ book.stock <= 0 ? '缺货' : '立即购买' }}
            </button>
            <button @click="goToReview" class="btn-review">
              查看评论
            </button>
          </div>
        </div>
      </div>
      <div class="book-description">
        <h2>内容简介</h2>
        <div class="description-content">
            {{ book.description || '暂无内容简介' }}
          </div>
      </div>
    </div>
    <div v-else class="loading">
      加载中...
    </div>
  </div>
</template>

<script>
import api from '../api/index.js';
import { getBookCoverPath } from '../utils/image.js';

export default {
  name: 'BookDetail',
  props: {
    id: {
      type: String,
      required: true
    }
  },
  data() {
    return {
      book: null,
      categoryName: ''
    }
  },
  methods: {
    async loadBookDetail() {
      try {
        // 使用API获取图书详情
        const response = await api.book.getBookDetail(parseInt(this.id));
        this.book = response.data;
        console.log('从数据库获取的图书详情:', this.book);
        
        // 获取分类名称
        if (this.book && this.book.categoryId) {
          await this.loadCategoryName(this.book.categoryId);
        }
      } catch (error) {
        console.error('获取图书详情失败:', error);
        this.book = null; // 清除mock数据，确保完全从后端获取
      }
    },

    // 处理图书封面路径
    getBookCoverPath(coverPath) {
      return getBookCoverPath(coverPath);
    },
    
    async loadCategoryName(categoryId) {
      try {
        const response = await api.bookCategory.getCategoryDetail(categoryId);
        this.categoryName = response.data?.categoryName || '未知分类';
      } catch (error) {
        console.error('获取分类名称失败:', error);
        this.categoryName = '未知分类';
      }
    },
    
    async addToCart() {
      try {
        await api.cart.addToCart({
          bookId: this.book.bookId,
          quantity: 1,
          checked: 1
        });
        alert(`已将《${this.book.bookName}》加入购物车`);
      } catch (error) {
        console.error('加入购物车失败:', error);
        // 检查是否需要登录
        if (error.response?.status === 401) {
          alert('请先登录');
          this.$router.push('/login');
        } else {
          alert('加入购物车失败，请稍后重试');
        }
      }
    },
    
    buyNow() {
      // 立即购买逻辑
      this.$router.push({
        path: '/order/confirm',
        query: { bookId: this.book.bookId, quantity: 1 }
      });
    },
    
    goToReview() {
      // 跳转到评论页面
      this.$router.push(`/book/${this.book.bookId}/review`);
    }
  },
  mounted() {
    this.loadBookDetail();
  },
  watch: {
    id(newId) {
      this.loadBookDetail();
    }
  }
}
</script>

<style scoped>
.book-detail {
  padding: 20px;
}

.book-content {
  display: flex;
  gap: 30px;
  margin-bottom: 40px;
  background-color: white;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.book-cover-large {
  flex-shrink: 0;
  width: 240px;
  height: 320px;
  background-color: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  text-align: center;
  border-radius: 4px;
}

.book-info-detail {
  flex: 1;
}

.book-info-detail h1 {
  color: #333;
  margin-bottom: 15px;
  font-size: 28px;
}

.author, .category {
  color: #666;
  margin-bottom: 10px;
  font-size: 16px;
}

.price-large {
  color: #ff6b6b;
  font-size: 32px;
  font-weight: bold;
  margin: 20px 0;
}

.stock {
  color: #28a745;
  margin-bottom: 30px;
}

.action-buttons {
  display: flex;
  gap: 20px;
}

.btn-add-to-cart,
.btn-buy-now {
  padding: 12px 30px;
  font-size: 16px;
  font-weight: bold;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-add-to-cart {
  background-color: #ffc107;
  color: #333;
}

.btn-buy-now {
  background-color: #ff6b6b;
  color: white;
}

.btn-review {
  background-color: #4ecdc4;
  color: white;
}

.btn-add-to-cart:hover:not(:disabled),
.btn-buy-now:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}

.btn-add-to-cart:disabled,
.btn-buy-now:disabled {
  background-color: #ccc;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.book-description {
  background-color: white;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.book-description h2 {
  color: #333;
  margin-bottom: 20px;
  font-size: 22px;
}

.description-content {
  color: #666;
  line-height: 1.8;
  font-size: 16px;
}

.loading {
  text-align: center;
  padding: 100px;
  color: #666;
  font-size: 18px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .book-content {
    flex-direction: column;
    align-items: center;
    padding: 20px;
  }
  
  .book-cover-large {
    width: 200px;
    height: 260px;
  }
  
  .book-info-detail h1 {
    text-align: center;
    font-size: 24px;
  }
  
  .action-buttons {
    flex-direction: column;
  }
  
  .btn-add-to-cart,
  .btn-buy-now {
    width: 100%;
  }
}
</style>