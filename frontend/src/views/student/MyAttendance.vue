<template>
  <div class="my-attendance">
    <el-card shadow="never">
      <div slot="header">
        <span>我的考勤</span>
      </div>
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="courseName" label="课程名称" width="150"></el-table-column>
        <el-table-column prop="teacherName" label="授课教师" width="100"></el-table-column>
        <el-table-column prop="attendanceDate" label="考勤日期" width="120"></el-table-column>
        <el-table-column prop="type" label="考勤状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getAttendanceType(scope.row.type)">{{ getAttendanceText(scope.row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注"></el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
import { getAttendanceByStudentId } from '@/api/common'

export default {
  name: 'MyAttendance',
  data() {
    return {
      loading: false,
      tableData: []
    }
  },
  computed: {
    studentId() {
      return this.$store.getters.relatedId
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    getAttendanceType(type) {
      const map = {
        1: 'success',
        2: 'warning',
        3: 'warning',
        4: 'danger',
        5: 'info'
      }
      return map[type] || 'info'
    },
    getAttendanceText(type) {
      const map = {
        1: '正常',
        2: '迟到',
        3: '早退',
        4: '旷课',
        5: '请假'
      }
      return map[type] || '未知'
    },
    loadData() {
      if (!this.studentId) return
      this.loading = true
      getAttendanceByStudentId(this.studentId)
        .then(res => {
          this.tableData = res.data
        })
        .finally(() => {
          this.loading = false
        })
    }
  }
}
</script>

<style scoped>
</style>
