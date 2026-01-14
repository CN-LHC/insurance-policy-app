import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/policies'
  },
  {
    path: '/policies',
    name: 'Policies',
    component: () => import('../views/PolicyList.vue'),
    meta: { title: '政策管理' }
  },
  {
    path: '/car-types',
    name: 'CarTypes',
    component: () => import('../views/CarTypeList.vue'),
    meta: { title: '车型管理' }
  },
  {
    path: '/companies',
    name: 'Companies',
    component: () => import('../views/CompanyList.vue'),
    meta: { title: '承保公司管理' }
  },
  {
    path: '/areas',
    name: 'Areas',
    component: () => import('../views/AreaList.vue'),
    meta: { title: '承保区域管理' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = `${to.meta.title || '首页'} - 车险政策管理系统`
  next()
})

export default router
