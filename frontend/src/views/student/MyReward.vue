<template>
  <div class="my-reward">
    <el-card shadow="never">
      <div slot="header">
        <span>我的奖惩</span>
      </div>
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="type" label="类型" width="80">
          <template slot-scope="scope">
            <el-tag :type="scope.row.type === 1 ? 'success' : 'danger'">{{ scope.row.type === 1 ? '奖励' : '惩罚' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" width="200"></el-table-column>
        <el-table-column prop="description" label="描述"></el-table-column>
        <el-table-column prop="amount" label="金额" width="100">
          <template slot-scope="scope">
            <span v-if="scope.row.amount">¥{{ scope.row.amount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="occurrenceDate" label="发生日期" width="120"></el-table-column>
        <el-table-column prop="approvalStatus" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag>{{ scope.row.approvalStatus }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
import { getRewardByStudentId } from '@/api/common'

export default {
  name: 'MyReward',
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
    loadData() {
      if (!this.studentId) return
      this.loading = true
      getRewardByStudentId(this.studentId)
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
