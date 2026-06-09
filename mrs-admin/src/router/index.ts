import { createRouter, createWebHashHistory } from 'vue-router'

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/Login.vue'),
      meta: { title: '登录' }
    },
    {
      path: '/',
      component: () => import('@/layout/MainLayout.vue'),
      redirect: '/dashboard',
      children: [
        {
          path: 'dashboard',
          name: 'Dashboard',
          component: () => import('@/views/dashboard/index.vue'),
          meta: { title: '工作台', icon: 'HomeFilled' }
        },
        {
          path: 'member',
          name: 'Member',
          component: () => import('@/views/member/index.vue'),
          meta: { title: '会员管理', icon: 'User' }
        },
        {
          path: 'pet',
          name: 'Pet',
          component: () => import('@/views/pet/index.vue'),
          meta: { title: '宠物档案', icon: 'Guide' }
        },
        {
          path: 'boarding',
          name: 'Boarding',
          component: () => import('@/views/boarding/index.vue'),
          meta: { title: '寄养管理', icon: 'House' }
        },
        {
          path: 'product',
          name: 'Product',
          component: () => import('@/views/product/index.vue'),
          meta: { title: '商品管理', icon: 'Goods' }
        },
        {
          path: 'service',
          name: 'Service',
          component: () => import('@/views/product/service.vue'),
          meta: { title: '服务管理', icon: 'SetUp' }
        },
        {
          path: 'order',
          name: 'Order',
          component: () => import('@/views/order/index.vue'),
          meta: { title: '收银开单', icon: 'Sell' }
        },
        {
          path: 'transaction',
          name: 'Transaction',
          component: () => import('@/views/member/transaction.vue'),
          meta: { title: '积分储值', icon: 'Money' }
        },
        {
          path: 'appointment',
          name: 'Appointment',
          component: () => import('@/views/appointment/index.vue'),
          meta: { title: '预约管理', icon: 'Calendar' }
        },
        {
          path: 'marketing',
          name: 'Marketing',
          component: () => import('@/views/marketing/index.vue'),
          meta: { title: '营销活动', icon: 'Present' }
        },
        {
          path: 'report',
          name: 'Report',
          component: () => import('@/views/report/index.vue'),
          meta: { title: '数据报表', icon: 'TrendCharts' }
        }
      ]
    }
  ]
})

router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
