<template>
  <div class="login-container">
    <div class="login-box">
      <h2 class="login-title">学生管理系统</h2>
      <el-form ref="loginForm" :model="loginForm" :rules="loginRules" class="login-form">
        <el-form-item prop="username">
          <el-input v-model="loginForm.username" placeholder="请输入用户名" prefix-icon="el-icon-user" size="large"></el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" prefix-icon="el-icon-lock" size="large" @keyup.enter.native="handleLogin"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" :loading="loading" @click="handleLogin" style="width: 100%;">登 录</el-button>
        </el-form-item>
      </el-form>
      <div class="login-tip">
        <p>管理员: admin / admin123</p>
        <p>教师: T2024001 / 123456</p>
        <p>学生: S2024001 / 123456</p>
      </div>
    </div>
  </div>
</template>

<script>
import { login } from '@/api/auth'

export default {
  name: 'Login',
  data() {
    return {
      loginForm: {
        username: '',
        password: ''
      },
      loginRules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
      },
      loading: false
    }
  },
  methods: {
    handleLogin() {
      this.$refs.loginForm.validate(valid => {
        if (valid) {
          this.loading = true
          login(this.loginForm)
            .then(res => {
              this.$store.dispatch('login', {
                token: res.data.token,
                userInfo: res.data
              })
              this.$message.success(res.message || '登录成功')
              this.$router.push('/dashboard')
            })
            .catch(() => {
              this.loading = false
            })
        }
      })
    }
  }
}
</script>

<style scoped lang="scss">
.login-container {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  justify-content: center;
  align-items: center;

  .login-box {
    width: 400px;
    background: rgba(255, 255, 255, 0.95);
    border-radius: 10px;
    padding: 40px;
    box-shadow: 0 15px 35px rgba(0, 0, 0, 0.2);

    .login-title {
      text-align: center;
      font-size: 28px;
      color: #333;
      margin-bottom: 30px;
      font-weight: 500;
    }

    .login-form {
      .el-input {
        height: 45px;
      }
    }

    .login-tip {
      margin-top: 20px;
      padding-top: 20px;
      border-top: 1px solid #eee;
      color: #999;
      font-size: 12px;
      line-height: 2;

      p {
        margin: 0;
      }
    }
  }
}
</style>
