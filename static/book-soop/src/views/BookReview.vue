<template>
  <div class="book-review">
    <h1>商品评论</h1>
    <div class="review-container">
      <!-- 商品信息 -->
      <div class="book-info" v-if="book">
        <div class="book-cover">
          <img v-if="book.coverImage" :src="getBookCoverPath(book.coverImage)" :alt="book.title">
          <span v-else>{{ book.title.charAt(0) }}</span>
        </div>
        <div class="book-details">
          <h2>{{ book.title }}</h2>
          <p>{{ book.author }}</p>
          <div class="rating">
            平均评分：
            <span class="stars" v-for="i in 5" :key="i">
              {{ i <= averageRating ? '★' : '☆' }}
            </span>
            <span class="score">{{ averageRating.toFixed(1) }}</span>
          </div>
        </div>
      </div>

      <!-- 评分筛选 -->
      <div class="filter-section">
        <span>筛选：</span>
        <button 
          v-for="filter in filters" 
          :key="filter.value"
          :class="{ active: currentFilter === filter.value }"
          @click="currentFilter = filter.value"
        >
          {{ filter.label }}
        </button>
      </div>

      <!-- 发表评论 -->
      <div class="review-form-section">
        <h3>发表评论</h3>
        <div class="form-content">
          <div class="rating-input">
            <span>您的评分：</span>
            <span 
              v-for="i in 5" 
              :key="i"
              class="star-rating"
              :class="{ active: i <= userRating }"
              @click="userRating = i"
            >
              ★
            </span>
          </div>
          <textarea 
            v-model="userComment" 
            placeholder="请输入您的评论内容..."
            maxlength="500"
          ></textarea>
          <div class="form-actions">
            <span class="char-count">{{ userComment.length }}/500</span>
            <button @click="submitReview" :disabled="!userRating || !userComment.trim()">提交评论</button>
          </div>
        </div>
      </div>

      <!-- 评论列表 -->
      <div class="review-list">
        <h3>用户评论 ({{ filteredReviews.length }})</h3>
        <div class="reviews" v-if="filteredReviews.length > 0">
          <div 
            v-for="review in filteredReviews" 
            :key="review.id"
            class="review-item"
          >
            <div class="review-header">
              <div class="user-info">
                <span class="user-avatar">{{ review.username ? review.username.charAt(0) : 'U' }}</span>
                <span class="username">{{ review.username || '匿名用户' }}</span>
              </div>
              <div class="review-date">{{ formatDate(review.create_time) }}</div>
            </div>
            <div class="review-rating">
              <span v-for="i in 5" :key="i">
                {{ i <= review.rating ? '★' : '☆' }}
              </span>
            </div>
            <div class="review-content">{{ review.content }}</div>
            <div class="review-actions">
              <button @click="likeReview(review.id)" class="like-btn">
                ❤️ {{ review.likes || 0 }}
              </button>
              <button @click="replyReview(review.id)" class="reply-btn">
                💬 回复
              </button>
            </div>
            
            <!-- 回复区域 -->
            <div v-if="replyToId === review.id" class="reply-section">
              <textarea 
                v-model="replyContent" 
                placeholder="请输入回复内容..."
                maxlength="200"
              ></textarea>
              <button @click="submitReply(review.id)" class="submit-reply">提交回复</button>
              <button @click="cancelReply" class="cancel-reply">取消</button>
            </div>
            
            <!-- 回复列表 -->
            <div class="replies" v-if="review.replies && review.replies.length > 0">
              <div 
                v-for="reply in review.replies" 
                :key="reply.id"
                class="reply-item"
              >
                <span class="reply-user">{{ reply.username || '匿名用户' }}：</span>
                <span class="reply-content">{{ reply.content }}</span>
                <span class="reply-time">{{ formatDate(reply.create_time) }}</span>
              </div>
            </div>
          </div>
        </div>
        <div v-else class="no-reviews">
          暂无评论，快来发表第一条评论吧！
        </div>
      </div>

      <!-- 分页 -->
      <div class="pagination" v-if="paginatedReviews.length > 0">
        <button 
          @click="currentPage = 1" 
          :disabled="currentPage === 1"
        >
          首页
        </button>
        <button 
          @click="currentPage--" 
          :disabled="currentPage === 1"
        >
          上一页
        </button>
        <span class="page-info">{{ currentPage }} / {{ totalPages }}</span>
        <button 
          @click="currentPage++" 
          :disabled="currentPage === totalPages"
        >
          下一页
        </button>
        <button 
          @click="currentPage = totalPages" 
          :disabled="currentPage === totalPages"
        >
          末页
        </button>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../api/index.js';
import { getToken } from '../utils/auth.js';
import { getBookCoverPath } from '../utils/image.js';

export default {
  name: 'BookReview',
  props: {
    bookId: {
      type: String,
      required: true
    }
  },
  data() {
    return {
      book: null,
      reviews: [],
      userRating: 0,
      userComment: '',
      replyToId: null,
      replyContent: '',
      currentFilter: 0, // 0: 全部, 1: 5星, 2: 4星, 3: 3星, 4: 2星, 5: 1星
      currentPage: 1,
      pageSize: 10,
      filters: [
        { label: '全部', value: 0 },
        { label: '5星', value: 1 },
        { label: '4星', value: 2 },
        { label: '3星', value: 3 },
        { label: '2星', value: 4 },
        { label: '1星', value: 5 }
      ]
    }
  },
  created() {
    this.loadBookInfo();
    this.loadReviews();
  },
  computed: {
    filteredReviews() {
      if (this.currentFilter === 0) {
        return this.reviews;
      }
      const targetRating = 6 - this.currentFilter; // 将1-5映射到5-1
      return this.reviews.filter(review => review.rating === targetRating);
    },
    paginatedReviews() {
      const start = (this.currentPage - 1) * this.pageSize;
      const end = start + this.pageSize;
      return this.filteredReviews.slice(start, end);
    },
    totalPages() {
      return Math.ceil(this.filteredReviews.length / this.pageSize);
    },
    averageRating() {
      if (this.reviews.length === 0) return 0;
      const sum = this.reviews.reduce((acc, review) => acc + review.rating, 0);
      return sum / this.reviews.length;
    }
  },
  watch: {
    currentFilter() {
      this.currentPage = 1; // 切换筛选条件时重置到第一页
    },
    filteredReviews() {
      this.currentPage = 1; // 筛选结果变化时重置到第一页
    }
  },
  methods: {
    // 处理图书封面路径
    getBookCoverPath(coverPath) {
      return getBookCoverPath(coverPath);
    },
    
    async loadBookInfo() {
      try {
        const response = await api.book.getBookDetail(parseInt(this.bookId));
        this.book = response.data;
        console.log('从数据库获取的图书信息:', this.book);
      } catch (error) {
        console.error('获取图书信息失败:', error);
        this.book = null; // 清除mock数据，确保完全从后端获取
      }
    },
    
    async loadReviews() {
      try {
        // 由于后端没有提供评论相关接口，使用模拟数据
        this.reviews = [
          {
            id: 1,
            username: '张三',
            rating: 5,
            content: '这本书非常棒，内容深入浅出，非常适合JavaScript学习者！',
            create_time: '2024-05-15 10:30:00',
            likes: 15,
            replies: [
              {
                id: 1,
                username: '李四',
                content: '同感，我也觉得这本书很赞！',
                create_time: '2024-05-15 11:00:00'
              }
            ]
          },
          {
            id: 2,
            username: '王五',
            rating: 4,
            content: '内容不错，但有些地方讲解不够详细。',
            create_time: '2024-05-10 15:45:00',
            likes: 8,
            replies: []
          },
          {
            id: 3,
            username: '赵六',
            rating: 5,
            content: '这是我读过的最好的JavaScript书籍，强烈推荐！',
            create_time: '2024-05-08 09:20:00',
            likes: 23,
            replies: [
              {
                id: 2,
                username: '钱七',
                content: '已经下单了，期待阅读！',
                create_time: '2024-05-08 10:00:00'
              }
            ]
          }
        ];
      } catch (error) {
        console.error('获取评论失败:', error);
      }
    },
    
    formatDate(date) {
      if (!date) return '';
      const d = new Date(date);
      return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`;
    },
    
    async submitReview() {
      if (!this.userRating || !this.userComment.trim()) {
        alert('请填写评分和评论内容');
        return;
      }
      
      // 检查用户是否登录
      if (!getToken()) {
        alert('请先登录后再发表评论');
        this.$router.push('/login');
        return;
      }
      
      try {
        // 由于后端没有提供评论接口，模拟添加评论
        const newReview = {
          id: Date.now(),
          username: JSON.parse(localStorage.getItem('userInfo'))?.username || '匿名用户',
          rating: this.userRating,
          content: this.userComment,
          create_time: new Date(),
          likes: 0,
          replies: []
        };
        
        this.reviews.unshift(newReview);
        this.userRating = 0;
        this.userComment = '';
        alert('评论提交成功！');
      } catch (error) {
        alert('评论提交失败，请重试');
      }
    },
    
    replyReview(reviewId) {
      this.replyToId = this.replyToId === reviewId ? null : reviewId;
      this.replyContent = '';
    },
    
    cancelReply() {
      this.replyToId = null;
      this.replyContent = '';
    },
    
    async submitReply(reviewId) {
      if (!this.replyContent.trim()) {
        alert('请输入回复内容');
        return;
      }
      
      if (!getToken()) {
        alert('请先登录后再回复');
        this.$router.push('/login');
        return;
      }
      
      try {
        // 模拟添加回复
        const review = this.reviews.find(r => r.id === reviewId);
        if (review) {
          const newReply = {
            id: Date.now(),
            username: JSON.parse(localStorage.getItem('userInfo'))?.username || '匿名用户',
            content: this.replyContent,
            create_time: new Date()
          };
          
          if (!review.replies) {
            review.replies = [];
          }
          review.replies.push(newReply);
          this.replyToId = null;
          this.replyContent = '';
          alert('回复成功！');
        }
      } catch (error) {
        alert('回复失败，请重试');
      }
    },
    
    likeReview(reviewId) {
      const review = this.reviews.find(r => r.id === reviewId);
      if (review) {
        review.likes = (review.likes || 0) + 1;
      }
    }
  }
}
</script>

<style scoped>
.book-review {
  padding: 20px;
}

.review-container {
  background-color: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.book-info {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 30px;
  background-color: #f8f9fa;
  border-bottom: 1px solid #e0e0e0;
}

.book-cover {
  width: 120px;
  height: 160px;
  background-color: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.book-cover img {
  max-width: 100%;
  max-height: 100%;
}

.book-details h2 {
  margin: 0 0 10px 0;
  color: #333;
}

.book-details p {
  margin: 0 0 15px 0;
  color: #666;
}

.rating .stars {
  color: #ffcc00;
  font-size: 18px;
  margin: 0 2px;
}

.score {
  margin-left: 10px;
  font-weight: bold;
  color: #333;
}

.filter-section {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 20px 30px;
  border-bottom: 1px solid #e0e0e0;
}

.filter-section button {
  padding: 5px 15px;
  border: 1px solid #ddd;
  background-color: white;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.filter-section button.active {
  background-color: #ff6b6b;
  color: white;
  border-color: #ff6b6b;
}

.review-form-section {
  padding: 30px;
  border-bottom: 1px solid #e0e0e0;
}

.review-form-section h3 {
  margin: 0 0 20px 0;
  color: #333;
}

.rating-input {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 15px;
}

.star-rating {
  font-size: 24px;
  color: #ddd;
  cursor: pointer;
  transition: color 0.3s;
}

.star-rating.active {
  color: #ffcc00;
}

.review-form-section textarea {
  width: 100%;
  height: 120px;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  resize: vertical;
  font-family: inherit;
}

.form-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
}

.form-actions button {
  padding: 8px 20px;
  background-color: #ff6b6b;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.form-actions button:disabled {
  background-color: #ccc;
  cursor: not-allowed;
}

.review-list {
  padding: 30px;
}

.review-list h3 {
  margin: 0 0 20px 0;
  color: #333;
}

.review-item {
  padding: 20px 0;
  border-bottom: 1px solid #f0f0f0;
}

.review-item:last-child {
  border-bottom: none;
}

.review-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-avatar {
  width: 32px;
  height: 32px;
  background-color: #ff6b6b;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
}

.username {
  font-weight: bold;
  color: #333;
}

.review-date {
  color: #999;
  font-size: 14px;
}

.review-rating {
  color: #ffcc00;
  font-size: 16px;
  margin-bottom: 10px;
}

.review-content {
  line-height: 1.6;
  color: #333;
  margin-bottom: 10px;
}

.review-actions {
  display: flex;
  gap: 20px;
}

.like-btn, .reply-btn {
  background: none;
  border: none;
  cursor: pointer;
  color: #666;
  font-size: 14px;
}

.reply-section {
  margin-top: 15px;
  padding: 15px;
  background-color: #f8f9fa;
  border-radius: 4px;
}

.reply-section textarea {
  width: 100%;
  height: 60px;
  padding: 8px;
  border: 1px solid #ddd;
  border-radius: 4px;
  resize: vertical;
  font-family: inherit;
  margin-bottom: 10px;
}

.submit-reply, .cancel-reply {
  padding: 5px 15px;
  margin-right: 10px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.submit-reply {
  background-color: #4ecdc4;
  color: white;
}

.cancel-reply {
  background-color: #f0f0f0;
  color: #666;
}

.replies {
  margin-top: 15px;
  padding-left: 20px;
  border-left: 2px solid #e0e0e0;
}

.reply-item {
  margin-bottom: 10px;
  font-size: 14px;
  line-height: 1.5;
}

.reply-user {
  font-weight: bold;
  color: #333;
}

.reply-content {
  color: #666;
}

.reply-time {
  color: #999;
  margin-left: 10px;
}

.no-reviews {
  text-align: center;
  padding: 50px;
  color: #999;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 10px;
  padding: 20px 30px;
}

.pagination button {
  padding: 5px 15px;
  border: 1px solid #ddd;
  background-color: white;
  border-radius: 4px;
  cursor: pointer;
}

.pagination button:disabled {
  background-color: #f0f0f0;
  cursor: not-allowed;
  color: #999;
}

.page-info {
  margin: 0 10px;
}
</style>