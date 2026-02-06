import Main from '@/view/main'
import parentView from '@/components/parent-view'

/**
 * iview-admin中meta除了原生参数外可配置的参数:
 * meta: {
 *  hideInMenu: (false) 设为true后在左侧菜单不会显示该页面选项
 *  notCache: (false) 设为true后页面不会缓存
 *  access: (null) 可访问该页面的权限数组，当前路由设置的权限会影响子路由
 *  icon: (-) 该页面在左侧菜单、面包屑和标签导航处显示的图标，如果是自定义图标，需要在图标名称前加下划线'_'
 * }
 */

export default [
  {
    path: '/login',
    name: 'login',
    meta: {
      title: 'Login - 登录',
      hideInMenu: true
    },
    component: () => import('@/view/login/login.vue')
  },
  {
    path: '/',
    name: '_home',
    redirect: '/home',
    component: Main,
    meta: {
      hideInMenu: true,
      notCache: true
    },
    children: [
      {
        path: '/home',
        name: 'home',
        meta: {
          hideInMenu: true,
          title: '首页',
          notCache: true
        },
        component: () => import('@/view/single-page/home')
      }
    ]
  },
//{
//  path: '',
//  name: 'doc',
//  meta: {
//    title: '文档',
//    href: 'https://lison16.github.io/iview-admin-doc/#/',
//    icon: 'ios-book'
//  }
//},
//{
//  path: '/join',
//  name: 'join',
//  component: Main,
//  children: [
//    {
//      path: 'join_page',
//      name: 'join_page',
//      meta: {
//        icon: '_qq',
//        title: 'QQ群'
//      },
//      component: () => import('@/view/join-page.vue')
//    }
//  ]
//},
// {
// 	path: '/datas',
// 	name: 'datas',
// 	meta: {
//       icon: 'logo-buffer',
//       title: '原始数据'
//     },
//     component: Main,
//     children: [
//       {
//         path: 'jingcai_ouzhi',
//         name: 'jingcai_ouzhi',
//         meta: {
//           icon: 'md-trending-up',
//           title: '竞彩欧赔'
//         },
//         component: () => import('@/view/components/data/jingcai_ouzhi.vue')
//       },
//       {
//         path: 'jingcai_ouzhi_r',
//         name: 'jingcai_ouzhi_r',
//         meta: {
//           icon: 'md-grid',
//           title: '竞彩欧赔(让球)'
//         },
//         component: () => import('@/view/components/data/jingcai_ouzhi_r.vue')
//       },
//       {
//         path: 'sfc_ouzhi',
//         name: 'sfc_ouzhi',
//         meta: {
//           icon: 'md-trending-up',
//           title: '胜负彩欧赔'
//         },
//         component: () => import('@/view/components/data/sfc_ouzhi.vue')
//       },
//       {
//         path: 'sfc_ouzhi_r',
//         name: 'c',
//         meta: {
//           icon: 'md-grid',
//           title: '胜负彩欧赔(让球)'
//         },
//         component: () => import('@/view/components/data/sfc_ouzhi_r.vue')
//       }
//     ]
// },
//{
//  path: '/components',
//  name: 'components',
//  meta: {
//    icon: 'logo-buffer',
//    title: '组件'
//  },
//  component: Main,
//  children: [
//    {
//      path: 'count_to_page',
//      name: 'count_to_page',
//      meta: {
//        icon: 'md-trending-up',
//        title: '数字渐变'
//      },
//      component: () => import('@/view/components/count-to/count-to.vue')
//    },
//    {
//      path: 'tables_page',
//      name: 'tables_page',
//      meta: {
//        icon: 'md-grid',
//        title: '多功能表格'
//      },
//      component: () => import('@/view/components/tables/tables.vue')
//    },
//    {
//      path: 'split_pane_page',
//      name: 'split_pane_page',
//      meta: {
//        icon: 'md-pause',
//        title: '分割窗口'
//      },
//      component: () => import('@/view/components/split-pane/split-pane.vue')
//    },
//    {
//      path: 'markdown_page',
//      name: 'markdown_page',
//      meta: {
//        icon: 'logo-markdown',
//        title: 'Markdown编辑器'
//      },
//      component: () => import('@/view/components/markdown/markdown.vue')
//    },
//    {
//      path: 'editor_page',
//      name: 'editor_page',
//      meta: {
//        icon: 'ios-create',
//        title: '富文本编辑器'
//      },
//      component: () => import('@/view/components/editor/editor.vue')
//    },
//    {
//      path: 'icons_page',
//      name: 'icons_page',
//      meta: {
//        icon: '_bear',
//        title: '自定义图标'
//      },
//      component: () => import('@/view/components/icons/icons.vue')
//    }
//  ]
//},
  {
    path: '/analysis',
    name: 'analysis',
    meta: {
      icon: 'md-cloud-upload',
      title: '智能分析系统'
    },
    component: Main,
    children: [
      {
        path: 'jingcai_analysis',
        name: 'jingcai_analysis',
        meta: {
          icon: 'ios-document',
          title: '竞彩分析'
        },
        component: () => import('@/view/components/analysis/jingcai_analysis.vue')
      },
      {
        path: 'jingcai_charts',
        name: 'jingcai_charts',
        meta: {
          icon: 'md-clipboard',
          title: '竞彩图表'
        },
        component: () => import('@/view/components/analysis/jingcai_charts.vue')
      },
      {
        path: 'gskl_charts',
        name: 'gskl_charts',
        meta: {
          icon: 'md-clipboard',
          title: '重点公司凯利'
        },
        component: () => import('@/view/components/analysis/gskl_charts.vue')
      },
      {
        path: 'jingcai_jcp',
        name: 'jingcai_jcp',
        meta: {
          icon: 'md-clipboard',
          title: '交叉盘分析'
        },
        component: () => import('@/view/components/analysis/jingcai_jcp.vue')
      },
      {
        path: 'jingcai_recommend',
        name: 'jingcai_recommend',
        meta: {
          icon: 'ios-document',
          title: '竞彩推荐'
        },
        component: () => import('@/view/components/analysis/jingcai_recommend.vue')
      },
      {
        path: 'sfc_analysis',
        name: 'sfc_analysis',
        meta: {
          icon: 'md-clipboard',
          title: '胜负彩分析'
        },
        component: () => import('@/view/components/analysis/sfc_analysis.vue')
      },
      {
        path: 'sfc_charts',
        name: 'sfc_charts',
        meta: {
          icon: 'md-clipboard',
          title: '胜负彩图表'
        },
        component: () => import('@/view/components/analysis/sfc_charts.vue')
      },
      {
        path: 'sfc_recommend',
        name: 'sfc_recommend',
        meta: {
          icon: 'ios-document',
          title: '胜负彩推荐'
        },
        component: () => import('@/view/components/analysis/sfc_recommend.vue')
      }
    ]
  },
//{
//  path: '/excel',
//  name: 'excel',
//  meta: {
//    icon: 'ios-stats',
//    title: 'EXCEL导入导出'
//  },
//  component: Main,
//  children: [
//    {
//      path: 'upload-excel',
//      name: 'upload-excel',
//      meta: {
//        icon: 'md-add',
//        title: '导入EXCEL'
//      },
//      component: () => import('@/view/excel/upload-excel.vue')
//    },
//    {
//      path: 'export-excel',
//      name: 'export-excel',
//      meta: {
//        icon: 'md-download',
//        title: '导出EXCEL'
//      },
//      component: () => import('@/view/excel/export-excel.vue')
//    }
//  ]
//},
//{
//  path: '/tools_methods',
//  name: 'tools_methods',
//  meta: {
//    hide: true
//  },
//  component: Main,
//  children: [
//    {
//      path: 'tools_methods_page',
//      name: 'tools_methods_page',
//      meta: {
//        icon: 'ios-hammer',
//        title: '工具方法'
//      },
//      component: () => import('@/view/tools-methods/tools-methods.vue')
//    }
//  ]
//},
//{
//  path: '/directive',
//  name: 'directive',
//  meta: {
//    hide: true
//  },
//  component: Main,
//  children: [
//    {
//      path: 'directive_page',
//      name: 'directive_page',
//      meta: {
//        icon: 'ios-navigate',
//        title: '指令'
//      },
//      component: () => import('@/view/directive/directive.vue')
//    }
//  ]
//},
//{
//  path: '/multilevel',
//  name: 'multilevel',
//  meta: {
//    icon: 'md-menu',
//    title: '多级菜单'
//  },
//  component: Main,
//  children: [
//    {
//      path: 'level_2_1',
//      name: 'level_2_1',
//      meta: {
//        icon: 'md-funnel',
//        title: '二级-1'
//      },
//      component: () => import('@/view/multilevel/level-2-1.vue')
//    },
//    {
//      path: 'level_2_2',
//      name: 'level_2_2',
//      meta: {
//        access: ['super_admin'],
//        icon: 'md-funnel',
//        showAlways: true,
//        title: '二级-2'
//      },
//      component: parentView,
//      children: [
//        {
//          path: 'level_2_2_1',
//          name: 'level_2_2_1',
//          meta: {
//            icon: 'md-funnel',
//            title: '三级'
//          },
//          component: () => import('@/view/multilevel/level-2-2/level-3-1.vue')
//        }
//      ]
//    },
//    {
//      path: 'level_2_3',
//      name: 'level_2_3',
//      meta: {
//        icon: 'md-funnel',
//        title: '二级-3'
//      },
//      component: () => import('@/view/multilevel/level-2-3.vue')
//    },
//  ]
//},
  {
    path: '/argu',
    name: 'argu',
    meta: {
      hideInMenu: true
    },
    component: Main,
    children: [
      {
        path: 'params/:id',
        name: 'params',
        meta: {
          icon: 'md-flower',
          title: '动态路由'
        },
        component: () => import('@/view/argu-page/params.vue')
      },
      {
        path: 'query',
        name: 'query',
        meta: {
          icon: 'md-flower',
          title: '带参路由'
        },
        component: () => import('@/view/argu-page/query.vue')
      }
    ]
  },
  {
    path: '/401',
    name: 'error_401',
    meta: {
      hideInMenu: true
    },
    component: () => import('@/view/error-page/401.vue')
  },
  {
    path: '/500',
    name: 'error_500',
    meta: {
      hideInMenu: true
    },
    component: () => import('@/view/error-page/500.vue')
  },
  {
    path: '*',
    name: 'error_404',
    meta: {
      hideInMenu: true
    },
    component: () => import('@/view/error-page/404.vue')
  }
]
