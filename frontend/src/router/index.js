import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { title: '首页' }
  },
  {
    path: '/activities/list',
    name: 'ActivityList',
    component: () => import('@/views/activity/ActivityList.vue'),
    meta: { title: '活动列表' }
  },
  {
    path: '/activities/create',
    name: 'ActivityCreate',
    component: () => import('@/views/activity/ActivityCreate.vue'),
    meta: { title: '发布活动' }
  },
  {
    path: '/activities/edit/:id',
    name: 'ActivityEdit',
    component: () => import('@/views/activity/ActivityEdit.vue'),
    meta: { title: '编辑活动' }
  },
  {
    path: '/activities/detail/:id',
    name: 'ActivityDetail',
    component: () => import('@/views/activity/ActivityDetail.vue'),
    meta: { title: '活动详情' }
  },
  {
    path: '/registrations/my',
    name: 'MyRegistrations',
    component: () => import('@/views/registration/MyRegistrations.vue'),
    meta: { title: '我的报名' }
  },
  {
    path: '/registrations/review',
    name: 'RegistrationReview',
    component: () => import('@/views/registration/RegistrationReview.vue'),
    meta: { title: '报名审核' }
  },
  {
    path: '/service-records/my',
    name: 'MyServiceRecords',
    component: () => import('@/views/service/MyServiceRecords.vue'),
    meta: { title: '我的服务记录' }
  },
  {
    path: '/service-records/stats',
    name: 'ServiceStats',
    component: () => import('@/views/service/ServiceStats.vue'),
    meta: { title: '统计报表' }
  },
  {
    path: '/notifications',
    name: 'Notifications',
    component: () => import('@/views/Notifications.vue'),
    meta: { title: '消息通知' }
  },
  {
    path: '/users',
    name: 'UserManagement',
    component: () => import('@/views/UserManagement.vue'),
    meta: { title: '用户管理' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 校园志愿服务平台` : '校园志愿服务平台'
  next()
})

export default router
