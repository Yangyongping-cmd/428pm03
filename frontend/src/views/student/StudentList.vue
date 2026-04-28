<template>
  <div class="student-list">
    <el-card shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="学号/姓名/手机号" clearable @keyup.enter.native="handleSearch"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
          <el-button icon="el-icon-refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-row style="margin-bottom: 20px;">
        <el-button type="primary" icon="el-icon-plus" @click="handleAdd">新增</el-button>
        <el-button type="success" icon="el-icon-upload2" @click="handleExport">导出</el-button>
        <el-button type="warning" icon="el-icon-download" @click="handleImport">导入</el-button>
        <el-button type="info" icon="el-icon-document" @click="handleDownloadTemplate">下载模板</el-button>
        <el-button type="danger" icon="el-icon-delete" :disabled="multipleSelection.length === 0" @click="handleBatchDelete">批量删除</el-button>
      </el-row>

      <el-table :data="tableData" v-loading="loading" @selection-change="handleSelectionChange" border stripe>
        <el-table-column type="selection" width="55"></el-table-column>
        <el-table-column prop="studentNo" label="学号" width="120"></el-table-column>
        <el-table-column prop="name" label="姓名" width="80"></el-table-column>
        <el-table-column prop="gender" label="性别" width="60">
          <template slot-scope="scope">
            <span>{{ scope.row.gender === 1 ? '男' : '女' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="120"></el-table-column>
        <el-table-column prop="className" label="班级" width="180"></el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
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
        <el-form-item label="学号" prop="studentNo">
          <el-input v-model="form.studentNo" placeholder="请输入学号"></el-input>
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名"></el-input>
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio :label="1">男</el-radio>
            <el-radio :label="2">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="出生日期">
          <el-date-picker v-model="form.birthday" type="date" placeholder="选择日期" value-format="yyyy-MM-dd" style="width: 100%;"></el-date-picker>
        </el-form-item>
        <el-form-item label="身份证号">
          <el-input v-model="form.idCard" placeholder="请输入身份证号"></el-input>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="请输入手机号"></el-input>
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="请输入邮箱"></el-input>
        </el-form-item>
        <el-form-item label="家庭住址">
          <el-input v-model="form.address" placeholder="请输入家庭住址"></el-input>
        </el-form-item>
        <el-form-item label="班级">
          <el-select v-model="form.classId" placeholder="请选择班级" filterable style="width: 100%;">
            <el-option v-for="item in classList" :key="item.id" :label="item.className" :value="item.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="入学日期">
          <el-date-picker v-model="form.enrollmentDate" type="date" placeholder="选择日期" value-format="yyyy-MM-dd" style="width: 100%;"></el-date-picker>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">在读</el-radio>
            <el-radio :label="2">休学</el-radio>
            <el-radio :label="3">退学</el-radio>
            <el-radio :label="4">毕业</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit">确 定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="导入学生数据" :visible.sync="importVisible" width="500px">
      <el-upload
        class="upload-demo"
        drag
        :auto-upload="false"
        :on-change="handleFileChange"
        :limit="1"
        accept=".xlsx,.xls"
      >
        <i class="el-icon-upload"></i>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <div class="el-upload__tip" slot="tip">只能上传Excel文件，且不超过50MB</div>
      </el-upload>
      <div slot="footer" class="dialog-footer">
        <el-button @click="importVisible = false">取 消</el-button>
        <el-button type="primary" :loading="importLoading" @click="handleImportSubmit">导入</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getStudentPage, addStudent, updateStudent, deleteStudent, deleteStudents, exportTemplate, exportList, importStudent } from '@/api/student'
import { getClassList } from '@/api/common'

export default {
  name: 'StudentList',
  data() {
    return {
      loading: false,
      importLoading: false,
      tableData: [],
      total: 0,
      multipleSelection: [],
      classList: [],
      searchForm: {
        keyword: ''
      },
      pageQuery: {
        pageNum: 1,
        pageSize: 10
      },
      dialogVisible: false,
      importVisible: false,
      isEdit: false,
      form: {
        id: null,
        studentNo: '',
        name: '',
        gender: 1,
        birthday: null,
        idCard: '',
        phone: '',
        email: '',
        address: '',
        classId: null,
        enrollmentDate: null,
        status: 1
      },
      rules: {
        studentNo: [{ required: true, message: '请输入学号', trigger: 'blur' }],
        name: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
      },
      importFile: null
    }
  },
  computed: {
    dialogTitle() {
      return this.isEdit ? '编辑学生' : '新增学生'
    }
  },
  mounted() {
    this.loadData()
    this.loadClassList()
  },
  methods: {
    getStatusType(status) {
      const map = {
        1: 'success',
        2: 'warning',
        3: 'danger',
        4: 'info'
      }
      return map[status] || 'info'
    },
    getStatusText(status) {
      const map = {
        1: '在读',
        2: '休学',
        3: '退学',
        4: '毕业'
      }
      return map[status] || '未知'
    },
    loadData() {
      this.loading = true
      const params = {
        ...this.pageQuery,
        keyword: this.searchForm.keyword
      }
      getStudentPage(params)
        .then(res => {
          this.tableData = res.data.records
          this.total = res.data.total
        })
        .finally(() => {
          this.loading = false
        })
    },
    loadClassList() {
      getClassList().then(res => {
        this.classList = res.data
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
    handleSelectionChange(val) {
      this.multipleSelection = val
    },
    handleAdd() {
      this.isEdit = false
      this.form = {
        id: null,
        studentNo: '',
        name: '',
        gender: 1,
        birthday: null,
        idCard: '',
        phone: '',
        email: '',
        address: '',
        classId: null,
        enrollmentDate: null,
        status: 1
      }
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.isEdit = true
      this.form = { ...row }
      this.dialogVisible = true
    },
    handleDelete(row) {
      this.$confirm('确定要删除该学生吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteStudent(row.id).then(res => {
          this.$message.success(res.message)
          this.loadData()
        })
      }).catch(() => {})
    },
    handleBatchDelete() {
      const ids = this.multipleSelection.map(item => item.id)
      this.$confirm(`确定要删除选中的 ${ids.length} 条记录吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteStudents(ids).then(res => {
          this.$message.success(res.message)
          this.loadData()
        })
      }).catch(() => {})
    },
    handleSubmit() {
      this.$refs.form.validate(valid => {
        if (valid) {
          const promise = this.isEdit ? updateStudent(this.form) : addStudent(this.form)
          promise.then(res => {
            this.$message.success(res.message)
            this.dialogVisible = false
            this.loadData()
          })
        }
      })
    },
    handleExport() {
      exportList({ keyword: this.searchForm.keyword }).then(res => {
        const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
        const url = window.URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = url
        link.download = '学生信息列表.xlsx'
        link.click()
        window.URL.revokeObjectURL(url)
      })
    },
    handleImport() {
      this.importFile = null
      this.importVisible = true
    },
    handleFileChange(file) {
      this.importFile = file.raw
    },
    handleImportSubmit() {
      if (!this.importFile) {
        this.$message.warning('请选择要导入的文件')
        return
      }
      this.importLoading = true
      importStudent(this.importFile)
        .then(res => {
          this.$message.success(res.message)
          this.importVisible = false
          this.loadData()
        })
        .finally(() => {
          this.importLoading = false
        })
    },
    handleDownloadTemplate() {
      exportTemplate().then(res => {
        const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
        const url = window.URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = url
        link.download = '学生信息导入模板.xlsx'
        link.click()
        window.URL.revokeObjectURL(url)
      })
    }
  }
}
</script>

<style scoped>
.student-list {
  .el-upload-dragger {
    width: 100%;
  }
}
</style>
