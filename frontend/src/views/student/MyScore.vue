<template>
  <div class="my-score">
    <el-card shadow="never">
      <div slot="header">
        <span>我的成绩</span>
      </div>
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="courseName" label="课程名称" width="150"></el-table-column>
        <el-table-column prop="teacherName" label="授课教师" width="100"></el-table-column>
        <el-table-column prop="usualScore" label="平时成绩" width="100"></el-table-column>
        <el-table-column prop="examScore" label="考试成绩" width="100"></el-table-column>
        <el-table-column prop="totalScore" label="总成绩" width="100">
          <template slot-scope="scope">
            <span :style="{ color: scope.row.totalScore >= 60 ? '' : '#F56C6C' }">{{ scope.row.totalScore }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="grade" label="等级" width="100">
          <template slot-scope="scope">
            <el-tag :type="getGradeType(scope.row.grade)">{{ scope.row.grade }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="semester" label="学期" width="120"></el-table-column>
        <el-table-column prop="remark" label="备注"></el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
import { getScoreByStudentId } from '@/api/common'

export default {
  name: 'MyScore',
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
    getGradeType(grade) {
      const map = {
        '优秀': 'success',
        '良好': 'primary',
        '中等': 'warning',
        '及格': 'info',
        '不及格': 'danger'
      }
      return map[grade] || 'info'
    },
    loadData() {
      if (!this.studentId) return
      this.loading = true
      getScoreByStudentId(this.studentId)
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
