import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { requiresAuth: false, title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { requiresAuth: false, title: '注册' }
  },
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { requiresAuth: true, title: '首页 - 书影音足迹' }
  },
  {
    path: '/profile',
    name: 'UserCenter',
    component: () => import('@/views/UserCenter.vue'),
    meta: { requiresAuth: true, title: '个人中心' }
  },
  {
    path: '/users/:id',
    name: 'UserProfile',
    component: () => import('@/views/UserProfile.vue'),
    meta: { requiresAuth: true, title: '用户信息' }
  },
  {
    path: '/moments',
    name: 'MomentList',
    component: () => import('@/views/MomentList.vue'),
    meta: { requiresAuth: true, title: '动态广场' }
  },
  {
    path: '/moments/:id',
    name: 'MomentDetail',
    component: () => import('@/views/MomentDetail.vue'),
    meta: { requiresAuth: true, title: '动态详情' }
  },
  {
    path: '/my-interactions',
    name: 'MyInteractions',
    component: () => import('@/views/MyInteractions.vue'),
    meta: { requiresAuth: true, title: '我的评论 / 点赞 / 收藏' }
  },
  {
    path: '/search',
    name: 'Search',
    component: () => import('@/views/Search.vue'),
    meta: { requiresAuth: true, title: '搜索' }
  },
  {
    path: '/music',
    name: 'MusicList',
    component: () => import('@/views/MusicList.vue'),
    meta: { requiresAuth: true, title: '音乐榜单' }
  },
  {
    path: '/music/:id',
    name: 'MusicDetail',
    component: () => import('@/views/MusicDetail.vue'),
    meta: { requiresAuth: true, title: '音乐详情' }
  },
  {
    path: '/movies',
    name: 'MovieList',
    component: () => import('@/views/MovieList.vue'),
    meta: { requiresAuth: true, title: '电影榜单' }
  },
  {
    path: '/movies/:id',
    name: 'MovieDetail',
    component: () => import('@/views/MovieDetail.vue'),
    meta: { requiresAuth: true, title: '电影详情' }
  },
  {
    path: '/books',
    name: 'BookList',
    component: () => import('@/views/BookList.vue'),
    meta: { requiresAuth: true, title: '图书列表' }
  },
  {
    path: '/books/:id',
    name: 'BookDetail',
    component: () => import('@/views/BookDetail.vue'),
    meta: { requiresAuth: true, title: '图书详情' }
  },
  {
    path: '/reports',
    name: 'ReportDashboard',
    component: () => import('@/views/ReportDashboard.vue'),
    meta: { requiresAuth: true, title: '月度报告' }
  },
  {
    path: '/chat',
    name: 'Chat',
    component: () => import('@/views/Chat.vue'),
    meta: { requiresAuth: true, title: '好友聊天' }
  },
  
  // ============ 管理端路由 ============
  {
    path: '/admin/login',
    name: 'AdminLogin',
    component: () => import('@/views/admin/Login.vue'),
    meta: { title: '管理员登录' }
  },
  {
    path: '/admin',
    component: () => import('@/views/admin/Layout.vue'),
    redirect: '/admin/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '首页统计' }
      },
      {
        path: 'users',
        name: 'AdminUserManage',
        component: () => import('@/views/admin/UserManage.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'reports',
        name: 'AdminReportManage',
        component: () => import('@/views/admin/ReportManage.vue'),
        meta: { title: '举报管理' }
      },
      {
        path: 'audits',
        name: 'AdminAuditManage',
        component: () => import('@/views/admin/AuditManage.vue'),
        meta: { title: '审核管理' }
      },
      {
        path: 'books',
        name: 'AdminBookManage',
        component: () => import('@/views/admin/BookManage.vue'),
        meta: { title: '图书管理' }
      },
      {
        path: 'films',
        name: 'AdminFilmManage',
        component: () => import('@/views/admin/FilmManage.vue'),
        meta: { title: '电影管理' }
      },
      {
        path: 'musics',
        name: 'AdminMusicManage',
        component: () => import('@/views/admin/MusicManage.vue'),
        meta: { title: '音乐管理' }
      },
      {
        path: 'monthly-reports',
        name: 'AdminMonthlyReportManage',
        component: () => import('@/views/admin/ReportManageAdmin.vue'),
        meta: { title: '月度报告管理' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()

  if (to.meta?.title) {
    document.title = to.meta.title
  }

  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }

  if (to.meta.isAdmin && !userStore.userInfo?.isAdmin) {
    next({ path: '/' })
    return
  }

  next()
})

export default router
