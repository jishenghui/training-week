<template>
  <div class="home">
    <h1>欢迎来到图书商城</h1>
    <p>发现您喜爱的书籍，享受阅读的乐趣</p>
    
    <section class="banner">
      <div class="banner-content">
        <h2>探索知识的海洋</h2>
        <p>海量图书，应有尽有</p>
        <router-link to="/books" class="btn-primary">立即浏览</router-link>
      </div>
    </section>
    
    <section class="featured-books">
      <h2>推荐图书</h2>
      <div class="book-list">
            <div class="book-item" v-for="book in recommendedBooks" :key="book.bookId">
          <router-link :to="`/book/${book.bookId}`">
            <div class="book-cover">
              <img v-if="book.coverImage" :src="getBookCoverPath(book.coverImage)" :alt="book.bookName" style="max-width: 100%; max-height: 100%;">
              <span v-else>{{ book.bookName }}</span>
            </div>
            <div class="book-info">
              <h3>{{ book.bookName }}</h3>
              <p class="author">{{ book.author }}</p>
              <p class="price">¥{{ book.price }}</p>
            </div>
          </router-link>
        </div>
      </div>
    </section>
    
    <section class="categories">
      <h2>图书分类</h2>
      <div class="category-list">
        <div class="category-item" v-for="category in categories" :key="category.categoryId">
          <router-link :to="`/books?category=${category.categoryId}`">
            {{ category.categoryName }}
          </router-link>
        </div>
      </div>
    </section>
  </div>
</template>

<script>
import api from '../api/index.js';
import { getBookCoverPath } from '../utils/image.js';

export default {
  name: 'Home',
  data() {
    return {
      recommendedBooks: [],
      categories: []
    }
  },
  mounted() {
    this.fetchRecommendedBooks();
    this.fetchCategories();
  },
  methods: {
    // 获取推荐图书
    async fetchRecommendedBooks() {
      try {
        const response = await api.book.getRecommendedBooks(6);
        this.recommendedBooks = response.data || [];
        console.log('从数据库获取的推荐图书数据:', this.recommendedBooks);
      } catch (error) {
        console.error('获取推荐图书失败:', error);
        this.recommendedBooks = []; // 清除mock数据，确保完全从后端获取
      }
    },

    // 处理图书封面路径
    getBookCoverPath(coverPath) {
      return getBookCoverPath(coverPath);
    },
    
    // 获取图书分类
    async fetchCategories() {
      try {
        const response = await api.bookCategory.getTopCategories();
        // 根据后端返回的数据结构进行处理
        // 后端返回的数据结构: {code: 200, msg: "ok", data: [...]}
        console.log('从后端获取的分类数据:', response);
        if (response && response.code === 200 && response.data) {
          this.categories = response.data;
        } else {
          this.categories = [];
        }
      } catch (error) {
        console.error('获取分类失败:', error);
        // 使用用户提供的真实分类数据
        this.categories = [
          { categoryId: 1, categoryName: "文学", parentId: 0 },
          { categoryId: 2, categoryName: "科幻", parentId: 0 },
          { categoryId: 3, categoryName: "编程", parentId: 0 },
          { categoryId: 4, categoryName: "中国文学", parentId: 1 },
          { categoryId: 5, categoryName: "外国文学", parentId: 1 }
        ];
      }
    },
  }
}
</script>

<style scoped>
.home {
  padding: 20px;
}

h1 {
  text-align: center;
  color: #333;
  margin-bottom: 10px;
}

h1 + p {
  text-align: center;
  color: #666;
  margin-bottom: 40px;
}

.banner {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 60px 20px;
  border-radius: 8px;
  margin-bottom: 40px;
  text-align: center;
}

.banner h2 {
  font-size: 2.5em;
  margin-bottom: 10px;
}

.banner p {
  font-size: 1.2em;
  margin-bottom: 20px;
}

.btn-primary {
  display: inline-block;
  background-color: #fff;
  color: #667eea;
  padding: 12px 30px;
  border-radius: 4px;
  font-weight: bold;
  text-decoration: none;
  transition: all 0.3s ease;
}

.btn-primary:hover {
  background-color: #f0f0f0;
  transform: translateY(-2px);
}

.featured-books, .categories {
  margin-bottom: 40px;
}

.featured-books h2, .categories h2 {
  color: #333;
  margin-bottom: 20px;
  position: relative;
  padding-bottom: 10px;
}

.featured-books h2::after, .categories h2::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 60px;
  height: 3px;
  background-color: #667eea;
}

.book-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
}

.book-item {
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s ease;
}

.book-item:hover {
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
  transform: translateY(-5px);
}

.book-item a {
  text-decoration: none;
  color: inherit;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.book-cover {
  background-color: #f5f5f5;
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  text-align: center;
}

.book-info {
  padding: 15px;
  flex-grow: 1;
}

.book-info h3 {
  margin: 0 0 5px 0;
  font-size: 16px;
  color: #333;
}

.author {
  color: #666;
  font-size: 14px;
  margin: 0 0 10px 0;
}

.price {
  color: #ff6b6b;
  font-weight: bold;
  margin: 0;
}

.category-list {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
}

.category-item {
  flex: 1;
  min-width: 120px;
  text-align: center;
}

.category-item a {
  display: block;
  padding: 15px;
  background-color: #f8f9fa;
  border-radius: 8px;
  text-decoration: none;
  color: #333;
  transition: all 0.3s ease;
}

.category-item a:hover {
  background-color: #667eea;
  color: white;
}
</style>
<!-- </template> -->