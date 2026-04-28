import Vue from 'vue'
import VueRouter from 'vue-router'
import store from '../store'

Vue.use(VueRouter)

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '首页', requiresAuth: true, roles: ['ADMIN', 'TEACHER', 'STUDENT'] }
      },
      {
        path: 'student',
        name: 'Student',
        component: () => import('@/views/student/StudentList.vue'),
        meta: { title: '学生管理', requiresAuth: true, roles: ['ADMIN', 'TEACHER'] }
      },
      {
        path: 'class',
        name: 'Class',
        component: () => import('@/views/class/ClassList.vue'),
        meta: { title: '班级管理', requiresAuth: true, roles: ['ADMIN', 'TEACHER'] }
      },
      {
        path: 'course',
        name: 'Course',
        component: () => import('@/views/course/CourseList.vue'),
        meta: { title: '课程管理', requiresAuth: true, roles: ['ADMIN', 'TEACHER'] }
      },
      {
        path: 'score',
        name: 'Score',
        component: () => import('@/views/score/ScoreList.vue'),
        meta: { title: '成绩管理', requiresAuth: true, roles: ['ADMIN', 'TEACHER'] }
      },
      {
        path: 'attendance',
        name: 'Attendance',
        component: () => import('@/views/attendance/AttendanceList.vue'),
        meta: { title: '考勤管理', requiresAuth: true, roles: ['ADMIN', 'TEACHER'] }
      },
      {
        path: 'reward-punishment',
        name: 'RewardPunishment',
        component: () => import('@/views/reward/RewardList.vue'),
        meta: { title: '奖惩管理', requiresAuth: true, roles: ['ADMIN', 'TEACHER'] }
      },
      {
        path: 'my-score',
        name: 'MyScore',
        component: () => import('@/views/student/MyScore.vue'),
        meta: { title: '我的成绩', requiresAuth: true, roles: ['STUDENT'] }
      },
      {
        path: 'my-attendance',
        name: 'MyAttendance',
        component: () => import('@/views/student/MyAttendance.vue'),
        meta: { title: '我的考勤', requiresAuth: true, roles: ['STUDENT'] }
      },
      {
        path: 'my-reward',
        name: 'MyReward',
        component: () => import('@/views/student/MyReward.vue'),
        meta: { title: '我的奖惩', requiresAuth: true, roles: ['STUDENT'] }
      }
    ]
  }
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? to.meta.title + ' - 学生管理系统' : '学生管理系统'
  
  const token = store.getters.token
  const userRole = store.getters.userRole

  if (to.meta.requiresAuth !== false && !token) {
    next('/login')
    return
  }

  if (token && to.path === '/login') {
    next('/dashboard')
    return
  }

  if (to.meta.roles && to.meta.roles.length > 0) {
    if (to.meta.roles.includes(userRole)) {
      next()
    } else {
      Vue.prototype.$message.error('权限不足')
      next('/dashboard')
    }
    return
  }

  next()
})

export default router
