<template>
  <el-container style="height: 100%;">
    <el-aside width="220px" style="background-color: #304156;">
      <div class="logo">
        <span>学生管理系统</span>
      </div>
      <el-menu :default-active="activeMenu" :router="true" background-color="#304156" text-color="#bfcbd9" active-text-color="#409EFF" unique-opened>
        <el-menu-item index="/dashboard">
          <i class="el-icon-home"></i>
          <span>首页</span>
        </el-menu-item>
        
        <template v-if="isAdmin || isTeacher">
          <el-submenu index="1">
            <template slot="title">
              <i class="el-icon-user"></i>
              <span>学生管理</span>
            </template>
            <el-menu-item index="/student">学生列表</el-menu-item>
          </el-submenu>

          <el-submenu index="2">
            <template slot="title">
              <i class="el-icon-office-building"></i>
              <span>班级管理</span>
            </template>
            <el-menu-item index="/class">班级列表</el-menu-item>
          </el-submenu>

          <el-submenu index="3">
            <template slot="title">
              <i class="el-icon-notebook-2"></i>
              <span>课程管理</span>
            </template>
            <el-menu-item index="/course">课程列表</el-menu-item>
          </el-submenu>

          <el-submenu index="4">
            <template slot="title">
              <i class="el-icon-document"></i>
              <span>成绩管理</span>
            </template>
            <el-menu-item index="/score">成绩列表</el-menu-item>
          </el-submenu>

          <el-submenu index="5">
            <template slot="title">
              <i class="el-icon-time"></i>
              <span>考勤管理</span>
            </template>
            <el-menu-item index="/attendance">考勤列表</el-menu-item>
          </el-submenu>

          <el-submenu index="6">
            <template slot="title">
              <i class="el-icon-trophy"></i>
              <span>奖惩管理</span>
            </template>
            <el-menu-item index="/reward-punishment">奖惩列表</el-menu-item>
          </el-submenu>
        </template>

        <template v-if="isStudent">
          <el-submenu index="7">
            <template slot="title">
              <i class="el-icon-document"></i>
              <span>我的成绩</span>
            </template>
            <el-menu-item index="/my-score">成绩查询</el-menu-item>
          </el-submenu>

          <el-submenu index="8">
            <template slot="title">
              <i class="el-icon-time"></i>
              <span>我的考勤</span>
            </template>
            <el-menu-item index="/my-attendance">考勤查询</el-menu-item>
          </el-submenu>

          <el-submenu index="9">
            <template slot="title">
              <i class="el-icon-trophy"></i>
              <span>我的奖惩</span>
            </template>
            <el-menu-item index="/my-reward">奖惩查询</el-menu-item>
          </el-submenu>
        </template>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header style="height: 50px; line-height: 50px; background: #fff; border-bottom: 1px solid #ddd; display: flex; justify-content: space-between; align-items: center; padding: 0 20px;">
        <span style="font-size: 16px; font-weight: 500;">{{ pageTitle }}</span>
        <div class="header-right">
          <span style="margin-right: 20px;">欢迎您，{{ userName }} ({{ roleName }})</span>
          <el-button type="text" @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>
      <el-main style="background-color: #f5f7fa; padding: 20px;">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
import { logout } from '@/api/auth'

export default {
  name: 'Layout',
  computed: {
    activeMenu() {
      return this.$route.path
    },
    pageTitle() {
      return this.$route.meta.title || '首页'
    },
    userName() {
      return this.$store.getters.userName
    },
    userRole() {
      return this.$store.getters.userRole
    },
    roleName() {
      const roleMap = {
        'ADMIN': '管理员',
        'TEACHER': '教师',
        'STUDENT': '学生'
      }
      return roleMap[this.userRole] || this.userRole
    },
    isAdmin() {
      return this.userRole === 'ADMIN'
    },
    isTeacher() {
      return this.userRole === 'TEACHER'
    },
    isStudent() {
      return this.userRole === 'STUDENT'
    }
  },
  methods: {
    handleLogout() {
      this.$confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        logout().finally(() => {
          this.$store.dispatch('logout')
          this.$router.push('/login')
          this.$message.success('退出成功')
        })
      }).catch(() => {})
    }
  }
}
</script>

<style scoped lang="scss">
.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  font-size: 18px;
  color: #fff;
  background: rgba(0, 0, 0, 0.2);
  font-weight: 500;
}

.header-right {
  display: flex;
  align-items: center;
}

::v-deep .el-menu-item,
::v-deep .el-submenu__title {
  height: 50px;
  line-height: 50px;
}
</style>
