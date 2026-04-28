<template>
  <div class="class-list">
    <el-card shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="班级编号/班级名称" clearable @keyup.enter.native="handleSearch"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
          <el-button icon="el-icon-refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-row style="margin-bottom: 20px;">
        <el-button type="primary" icon="el-icon-plus" @click="handleAdd">新增</el-button>
      </el-row>

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="classNo" label="班级编号" width="120"></el-table-column>
        <el-table-column prop="className" label="班级名称" width="180"></el-table-column>
        <el-table-column prop="teacherName" label="班主任" width="100"></el-table-column>
        <el-table-column prop="studentCount" label="学生人数" width="100"></el-table-column>
        <el-table-column prop="grade" label="年级" width="100"></el-table-column>
        <el-table-column prop="major" label="专业" width="120"></el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">{{ scope.row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template slot-scope="scope">
            <el-button type="text" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="text" size="small" style="color: #F56C6C;" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        class="pagination-container"
        v-model:current-page="pageQuery.pageNum"
        v-model:page-size="pageQuery.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      ></el-pagination>
    </el-card>

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="600px" :close-on-click-modal="false">
      <el-form ref="form" :model="form" :rules="rules" label-width="100px" class="form-container">
        <el-form-item label="班级编号" prop="classNo">
          <el-input v-model="form.classNo" placeholder="请输入班级编号"></el-input>
        </el-form-item>
        <el-form-item label="班级名称" prop="className">
          <el-input v-model="form.className" placeholder="请输入班级名称"></el-input>
        </el-form-item>
        <el-form-item label="年级">
          <el-input v-model="form.grade" placeholder="请输入年级"></el-input>
        </el-form-item>
        <el-form-item label="专业">
          <el-input v-model="form.major" placeholder="请输入专业"></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="2">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getClassPage, addClass, updateClass, deleteClass } from '@/api/common'

export default {
  name: 'ClassList',
  data() {
    return {
      loading: false,
      tableData: [],
      total: 0,
      searchForm: {
        keyword: ''
      },
      pageQuery: {
        pageNum: 1,
        pageSize: 10
      },
      dialogVisible: false,
      isEdit: false,
      form: {
        id: null,
        classNo: '',
        className: '',
        grade: '',
        major: '',
        status: 1,
        description: ''
      },
      rules: {
        classNo: [{ required: true, message: '请输入班级编号', trigger: 'blur' }],
        className: [{ required: true, message: '请输入班级名称', trigger: 'blur' }]
      }
    }
  },
  computed: {
    dialogTitle() {
      return this.isEdit ? '编辑班级' : '新增班级'
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    loadData() {
      this.loading = true
      const params = {
        ...this.pageQuery,
        keyword: this.searchForm.keyword
      }
      getClassPage(params)
        .then(res => {
          this.tableData = res.data.records
          this.total = res.data.total
        })
        .finally(() => {
          this.loading = false
        })
    },
    handleSearch() {
      this.pageQuery.pageNum = 1
      this.loadData()
    },
    handleReset() {
      this.searchForm.keyword = ''
      this.handleSearch()
    },
    handleSizeChange(val) {
      this.pageQuery.pageSize = val
      this.loadData()
    },
    handleCurrentChange(val) {
      this.pageQuery.pageNum = val
      this.loadData()
    },
    handleAdd() {
      this.isEdit = false
      this.form = {
        id: null,
        classNo: '',
        className: '',
        grade: '',
        major: '',
        status: 1,
        description: ''
      }
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.isEdit = true
      this.form = { ...row }
      this.dialogVisible = true
    },
    handleDelete(row) {
      this.$confirm('确定要删除该班级吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteClass(row.id).then(res => {
          this.$message.success(res.message)
          this.loadData()
        })
      }).catch(() => {})
    },
    handleSubmit() {
      this.$refs.form.validate(valid => {
        if (valid) {
          const promise = this.isEdit ? updateClass(this.form) : addClass(this.form)
          promise.then(res => {
            this.$message.success(res.message)
            this.dialogVisible = false
            this.loadData()
          })
        }
      })
    }
  }
}
</script>

<style scoped>
</style>
