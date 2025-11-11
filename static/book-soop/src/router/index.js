import { createRouter, createWebHistory } from 'vue-router'

// 懒加载路由组件
const Home = () => import('@/views/Home.vue')
const BookList = () => import('@/views/BookList.vue')
const BookDetail = () => import('@/views/BookDetail.vue')
const ShoppingCart = () => import('@/views/ShoppingCart.vue')
const UserCenter = () => import('@/views/UserCenter.vue')
const Login = () => import('@/views/Login.vue')
const Register = () => import('@/views/Register.vue')
const OrderConfirm = () => import('@/views/OrderConfirm.vue')
const Orders = () => import('@/views/Orders.vue')
const OrderDetail = () => import('@/views/OrderDetail.vue')
const BookReview = () => import('@/views/BookReview.vue')

// 路由配置
const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home,
    meta: {
      title: '图书商城首页'
    }
  },
  {
    path: '/books',
    name: 'BookList',
    component: BookList,
    meta: {
      title: '图书列表'
    }
  },
  {
    path: '/book/:id',
    name: 'BookDetail',
    component: BookDetail,
    props: true,
    meta: {
      title: '图书详情'
    }
  },
  {
    path: '/cart',
    name: 'ShoppingCart',
    component: ShoppingCart,
    meta: {
      title: '购物车',
      requiresAuth: true
    }
  },
  {
    path: '/user',
    name: 'UserCenter',
    component: UserCenter,
    meta: {
      title: '用户中心',
      requiresAuth: true
    }
  },
  {
    path: '/login',
    name: 'Login',
    component: Login,
    meta: {
      title: '登录'
    }
  },
  {
    path: '/register',
    name: 'Register',
    component: Register,
    meta: {
      title: '注册'
    }
  },
  {
    path: '/order/confirm',
    name: 'OrderConfirm',
    component: OrderConfirm,
    meta: {
      title: '确认订单',
      requiresAuth: true
    }
  },
  {
    path: '/orders',
    name: 'Orders',
    component: Orders,
    meta: {
      title: '我的订单',
      requiresAuth: true
    }
  },
  {
    path: '/order/:id',
    name: 'OrderDetail',
    component: OrderDetail,
    props: true,
    meta: {
      title: '订单详情',
      requiresAuth: true
    }
  },
  {
    path: '/book/:bookId/review',
    name: 'BookReview',
    component: BookReview,
    props: true,
    meta: {
      title: '商品评论',
      requiresAuth: true
    }
  },
  // 404 页面
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    redirect: '/'
  }
]

// 创建路由实例
const router = createRouter({
  history: createWebHistory(),
  routes,
  // 滚动行为
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    } else {
      return { top: 0 }
    }
  }
})

// 全局前置守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title || '图书商城'
  
  // 验证是否需要登录
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth)
  // 检查是否已登录（通过Spring Session，兼容原有token逻辑）
  const isLoggedIn = localStorage.getItem('bookUser') || localStorage.getItem('isLoggedIn') === 'true'
  
  if (requiresAuth && !isLoggedIn) {
    // 需要登录但未登录，重定向到登录页
    next({
      path: '/login',
      query: { redirect: to.fullPath } // 记录原始路径，以便登录后跳转回来
    })
  } else {
    next()
  }
})

// 全局后置钩子
router.afterEach((to, from) => {
  // 可以在这里添加一些页面切换后的操作，如页面访问统计等
})

export default router