<template>
  <div class="book-list-page">
    <h1>图书列表</h1>
    
    <div class="filter-section">
      <div class="category-filter">
        <label>分类筛选：</label>
        <select v-model="selectedCategory" @change="filterBooks">
          <option value="0">全部分类</option>
          <option v-for="category in categories" :key="category.categoryId" :value="category.categoryId">
            {{ category.categoryName }}
          </option>
        </select>
      </div>
      
      <div class="search-box">
        <input 
          type="text" 
          v-model="searchKeyword"
          @input="filterBooks"
          placeholder="搜索书名或作者"
        />
      </div>
      
      <div class="sort-box">
        <label>排序方式：</label>
        <select v-model="sortBy" @change="sortBooks">
          <option value="default">默认排序</option>
          <option value="price-asc">价格从低到高</option>
          <option value="price-desc">价格从高到低</option>
          <option value="name-asc">书名A-Z</option>
        </select>
      </div>
    </div>
    
    <div class="books-container">
      <div class="book-item" v-for="book in filteredBooks" :key="book.bookId">
        <router-link :to="`/book/${book.bookId}`">
          <div class="book-cover">
            <img v-if="book.coverImage" :src="getBookCoverPath(book.coverImage)" :alt="book.bookName" style="max-width: 100%; max-height: 100%;">
            <span v-else>{{ book.bookName }}</span>
          </div>
          <div class="book-info">
            <h3>{{ book.bookName }}</h3>
            <p class="author">{{ book.author }}</p>
            <p class="category">{{ getCategoryName(book.categoryId) }}</p>
            <p class="price">¥{{ book.price }}</p>
          </div>
        </router-link>
      </div>
      
      <div v-if="filteredBooks.length === 0" class="no-result">
        没有找到符合条件的图书
      </div>
    </div>
    
    <div class="pagination" v-if="filteredBooks.length > 0">
      <button @click="currentPage--" :disabled="currentPage === 1">上一页</button>
      <span>第 {{ currentPage }} 页，共 {{ totalPages }} 页</span>
      <button @click="currentPage++" :disabled="currentPage === totalPages">下一页</button>
    </div>
  </div>
</template>

<script>
import api from '../api/index.js';
import { getBookCoverPath } from '../utils/image.js';

export default {
  name: 'BookList',
  data() {
    return {
      books: [],
      categories: [],
      selectedCategory: '0',
      searchKeyword: '',
      sortBy: 'default',
      currentPage: 1,
      pageSize: 10
    }
  },
  computed: {
    filteredBooks() {
      let result = this.books;
      
      // 分类筛选
      if (this.selectedCategory !== '0') {
        result = result.filter(book => book.categoryId === parseInt(this.selectedCategory));
      }
      
      // 关键词搜索
      if (this.searchKeyword) {
        const keyword = this.searchKeyword.toLowerCase();
        result = result.filter(book => 
          book.title.toLowerCase().includes(keyword) || 
          book.author.toLowerCase().includes(keyword)
        );
      }
      
      // 排序
      if (this.sortBy !== 'default') {
        result = [...result].sort((a, b) => {
          switch(this.sortBy) {
            case 'price-asc':
              return a.price - b.price;
            case 'price-desc':
              return b.price - a.price;
            case 'name-asc':
              return a.title.localeCompare(b.title);
            default:
              return 0;
          }
        });
      }
      
      return result;
    },
    totalPages() {
      return Math.ceil(this.filteredBooks.length / this.pageSize);
    }
  },
  methods: {
    async filterBooks() {
      this.currentPage = 1; // 重置为第一页
      await this.loadBooks(); // 重新从API获取图书数据
    },

    // 处理图书封面路径
    getBookCoverPath(coverPath) {
      return getBookCoverPath(coverPath);
    },
    sortBooks() {
      // 排序会在 computed 属性中自动处理
      // 由于排序是在前端进行的，不需要重新调用API
    },
    getCategoryName(categoryId) {
      const category = this.categories.find(cat => cat.categoryId === categoryId);
      return category ? category.categoryName : '未知分类';
    },
    
    // 获取分类数据
    async loadCategories() {
      try {
        const response = await api.bookCategory.getTopCategories();
        // 根据后端返回的数据结构进行处理
        // 后端返回的数据结构: {code: 200, msg: "ok", data: [...]}
        // 使用用户提供的真实分类数据结构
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
    async loadBooks() {
      try {
        // 根据当前筛选条件从API获取图书数据
        let response;
        
        // 如果有选中的分类，则按分类获取图书
        if (this.selectedCategory !== '0') {
          response = await api.book.getBooksByCategory(parseInt(this.selectedCategory));
        }
        // 如果有关键词，则搜索图书
        else if (this.searchKeyword) {
          response = await api.book.searchBooks(this.searchKeyword);
        }
        // 否则获取所有图书
        else {
          response = await api.book.getBookList();
        }
        
        // 从响应中获取图书数据
        this.books = response.data || [];
        
        console.log('从数据库获取的图书数据:', this.books);
      } catch (error) {
        console.error('获取图书数据失败:', error);
        this.books = [];
      }
    }
  },
  mounted() {
    this.loadBooks();
    this.loadCategories();
    // 从 URL 查询参数获取分类信息
    const categoryParam = this.$route.query.category;
    if (categoryParam) {
      this.selectedCategory = categoryParam;
    }
  },
  watch: {
    $route(to) {
      const categoryParam = to.query.category;
      if (categoryParam) {
        this.selectedCategory = categoryParam;
      }
    }
  }
}
</script>

<style scoped>
.book-list-page {
  padding: 20px;
}

h1 {
  color: #333;
  margin-bottom: 30px;
}

.filter-section {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-bottom: 30px;
  padding: 20px;
  background-color: #f8f9fa;
  border-radius: 8px;
}

.category-filter, .sort-box {
  display: flex;
  align-items: center;
  gap: 10px;
}

.category-filter label, .sort-box label {
  font-weight: bold;
  color: #333;
}

select {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: white;
  cursor: pointer;
}

.search-box input {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  min-width: 250px;
}

.books-container {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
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
}

.book-info h3 {
  margin: 0 0 5px 0;
  font-size: 16px;
  color: #333;
}

.author, .category {
  color: #666;
  font-size: 14px;
  margin: 0 0 5px 0;
}

.price {
  color: #ff6b6b;
  font-weight: bold;
  margin: 0;
}

.no-result {
  grid-column: 1 / -1;
  text-align: center;
  padding: 40px;
  color: #666;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
}

.pagination button {
  padding: 8px 16px;
  background-color: #667eea;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.pagination button:hover:not(:disabled) {
  background-color: #5a67d8;
}

.pagination button:disabled {
  background-color: #ccc;
  cursor: not-allowed;
}

.pagination span {
  color: #666;
}
</style>