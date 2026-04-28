<template>
  <div class="dashboard-container">
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #409EFF;">
              <i class="el-icon-user"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.studentCount }}</div>
              <div class="stat-label">学生总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #67C23A;">
              <i class="el-icon-office-building"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.classCount }}</div>
              <div class="stat-label">班级总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #E6A23C;">
              <i class="el-icon-notebook-2"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.courseCount }}</div>
              <div class="stat-label">课程总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #F56C6C;">
              <i class="el-icon-s-custom"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.teacherCount }}</div>
              <div class="stat-label">教师总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card shadow="never">
          <div slot="header">
            <span>系统说明</span>
          </div>
          <div class="system-info">
            <p>欢迎使用学生管理系统！</p>
            <ul>
              <li v-if="isAdmin"><strong>管理员</strong>：拥有系统所有权限，可管理所有数据</li>
              <li v-if="isTeacher"><strong>教师</strong>：可管理学生信息、录入成绩、登记考勤等</li>
              <li v-if="isStudent"><strong>学生</strong>：可查看个人成绩、考勤、奖惩记录等</li>
            </ul>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never">
          <div slot="header">
            <span>快捷操作</span>
          </div>
          <div class="quick-actions">
            <el-button v-if="isAdmin || isTeacher" type="primary" icon="el-icon-plus" @click="$router.push('/student')">
              学生管理
            </el-button>
            <el-button v-if="isAdmin || isTeacher" type="success" icon="el-icon-document" @click="$router.push('/score')">
              成绩管理
            </el-button>
            <el-button v-if="isAdmin || isTeacher" type="warning" icon="el-icon-time" @click="$router.push('/attendance')">
              考勤管理
            </el-button>
            <el-button v-if="isStudent" type="primary" icon="el-icon-view" @click="$router.push('/my-score')">
              我的成绩
            </el-button>
            <el-button v-if="isStudent" type="success" icon="el-icon-view" @click="$router.push('/my-attendance')">
              我的考勤
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
export default {
  name: 'Dashboard',
  data() {
    return {
      stats: {
        studentCount: 0,
        classCount: 0,
        courseCount: 0,
        teacherCount: 0
      }
    }
  },
  computed: {
    isAdmin() {
      return this.$store.getters.userRole === 'ADMIN'
    },
    isTeacher() {
      return this.$store.getters.userRole === 'TEACHER'
    },
    isStudent() {
      return this.$store.getters.userRole === 'STUDENT'
    }
  },
  mounted() {
    this.loadStats()
  },
  methods: {
    loadStats() {
      this.stats = {
        studentCount: '---',
        classCount: '---',
        courseCount: '---',
        teacherCount: '---'
      }
    }
  }
}
</script>

<style scoped lang="scss">
.dashboard-container {
  .stat-card {
    .stat-content {
      display: flex;
      align-items: center;
      
      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 20px;
        
        i {
          font-size: 30px;
          color: #fff;
        }
      }
      
      .stat-info {
        .stat-value {
          font-size: 28px;
          font-weight: 600;
          color: #333;
        }
        
        .stat-label {
          font-size: 14px;
          color: #999;
          margin-top: 5px;
        }
      }
    }
  }
  
  .system-info {
    p {
      font-size: 16px;
      color: #333;
      margin-bottom: 15px;
    }
    
    ul {
      padding-left: 20px;
      
      li {
        line-height: 2;
        color: #666;
      }
    }
  }
  
  .quick-actions {
    .el-button {
      margin: 5px;
    }
  }
}
</style>
