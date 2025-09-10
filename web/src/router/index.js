import Vue from 'vue'
import Router from 'vue-router'

Vue.use(Router)

/* Layout */
import Layout from '@/layout'

/**
 * Note: sub-menu only appear when route children.length >= 1
 * Detail see: https://panjiachen.github.io/vue-element-admin-site/guide/essentials/router-and-nav.html
 *
 * hidden: true                   if set true, item will not show in the sidebar(default is false)
 * alwaysShow: true               if set true, will always show the root menu
 *                                if not set alwaysShow, when item has more than one children route,
 *                                it will becomes nested mode, otherwise not show the root menu
 * redirect: noRedirect           if set noRedirect will no redirect in the breadcrumb
 * name:'router-name'             the name is used by <keep-alive> (must set!!!)
 * meta : {
    roles: ['admin','editor']    control the page roles (you can set multiple roles)
    title: 'title'               the name show in sidebar and breadcrumb (recommend set)
    icon: 'svg-name'/'el-icon-x' the icon show in the sidebar
    breadcrumb: false            if set false, the item will hidden in breadcrumb(default is true)
    activeMenu: '/example/list'  if set path, the sidebar will highlight the path you set
  }
 */

/**
 * constantRoutes
 * a base page that does not have permission requirements
 * all roles can be accessed
 */
export const constantRoutes = [
  {
    path: '/login',
    component: () => import('@/views/login/index'),
    hidden: true
  },

  {
    path: '/404',
    component: () => import('@/views/404'),
    hidden: true
  },

  {
    path: '/',
    component: Layout,
    redirect: '/home',
    children: [{
      path: 'home',
      name: 'exchange',
      component: () => import('@/views/dashboard/index'),
      meta: { title: 'exchange', icon: 'dashboard' }
    }]
  },

  {
    path: '/nebula',
    component: Layout,
    name: 'nebula 配置',
     children: [
          {
            path: '',
            component: () => import('@/views/nebula/index'),
            meta: { title: 'nebula 配置', icon: 'el-icon-s-help' }
          }
        ]
  },

  {
    path: '/error',
    component: Layout,
    children: [
      {
        path: '/error',
        name: 'error 配置',
        component: () => import('@/views/error/index'),
        meta: { title: 'error 配置', icon: 'form' }
      }
    ]
  },

  {
    path: '/checkpoint',
    component: Layout,
    name: 'checkpoint 配置',
     children: [
            {
                path: '/checkpoint',
                component: () => import('@/views/checkpoint/index'),
                name: 'checkpoint',
                meta: { title: 'checkpoint 配置', icon: 'el-icon-s-help'}
            }
        ]

  },

  {
    path: '/sources',
    component: Layout,
    redirect: '/sources/hdfs',
    name: '数据源配置',
    meta: { title: '数据源配置', icon: 'el-icon-setting'},
    children: [
        {
            path: 'hdfs',
            component: () => import('@/views/sources/hdfs'),
            name: 'hdfs',
            meta: { title: 'HDFS配置', icon: 'el-icon-s-help'}
        },
        {
            path: 'jdbc',
            component: () => import('@/views/sources/jdbc'),
            name: 'jdbc',
            meta: { title: 'JDBC配置', icon: 'el-icon-s-help'}
        },
        {
            path: 'hive',
            component: () => import('@/views/sources/hive'),
            name: 'hive',
            meta: { title: 'HIVE配置', icon: 'el-icon-s-help'}
        },
        {
            path: '/sources/nebula3',
            component: () => import('@/views/sources/nebula3'),
            name: 'nebula3',
            meta: { title: 'NEBULA3配置', icon: 'el-icon-s-help'}
        },
        {
            path: '/sources/maxcompute',
            component: () => import('@/views/sources/maxcompute'),
            name: 'maxcompute',
            meta: { title: 'MAXCOMPUTE配置', icon: 'el-icon-s-help'}
        }
    ]
  },

  {
    path: '/configs',
    component: Layout,
    name: '生成配置',
     children: [
            {
                path: '',
                component: () => import('@/views/config/index'),
                name: 'config',
                meta: { title: '生成配置', icon: 'el-icon-s-help'}
            }
        ]
  },

  {
    path: '/import',
    component: Layout,
    name: '导入',
     children: [
            {
                path: '',
                component: () => import('@/views/import/index'),
                name: 'config',
                meta: { title: '提交导入', icon: 'el-icon-s-help'}
            }
        ]
  },


  {
    path: '/doc',
    component: Layout,
    children: [
        {
            path: 'https://internal-docs.yueshu.com.cn/5.1.1/utilities/exchange/',
            meta: { title: '文档', icon: 'link' }
        }
    ]
  },

  // 404 page must be placed at the end !!!
  { path: '*', redirect: '/404', hidden: true }
]

const createRouter = () => new Router({
  // mode: 'history', // require service support
  scrollBehavior: () => ({ y: 0 }),
  routes: constantRoutes
})

const router = createRouter()

// Detail see: https://github.com/vuejs/vue-router/issues/1234#issuecomment-357941465
export function resetRouter() {
  const newRouter = createRouter()
  router.matcher = newRouter.matcher // reset router
}

export default router
