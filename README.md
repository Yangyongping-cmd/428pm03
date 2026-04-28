# 学生管理系统

一个基于 Spring Boot + Vue.js 的学生管理系统，支持管理员、教师、学生三种角色。

## 技术栈

### 后端
- **框架**: Spring Boot 2.7.18
- **安全**: Spring Security + JWT
- **ORM**: MyBatis-Plus 3.5.3.1
- **数据库**: MySQL 8.0
- **工具库**: Hutool, Apache POI

### 前端
- **框架**: Vue.js 2.7
- **UI组件库**: Element UI 2.15
- **路由**: Vue Router
- **状态管理**: Vuex
- **HTTP客户端**: Axios

## 功能特性

### 角色权限
- **管理员(ADMIN)**: 系统所有权限，包括用户管理、数据维护等
- **教师(TEACHER)**: 学生管理、成绩录入、考勤登记、奖惩记录等
- **学生(STUDENT)**: 查看个人信息、成绩、课表、考勤、奖惩记录等

### 核心模块
1. **用户认证**: JWT令牌认证，支持权限控制
2. **学生管理**: 增删改查、Excel批量导入导出
3. **班级管理**: 班级信息维护
4. **课程管理**: 课程信息维护
5. **成绩管理**: 成绩录入、自动计算总分和等级
6. **考勤管理**: 考勤记录登记
7. **奖惩管理**: 奖惩记录管理

## 项目结构

```
student-management-system/
├── backend/                    # 后端项目
│   ├── src/main/
│   │   ├── java/com/student/
│   │   │   ├── config/         # 配置类
│   │   │   ├── controller/     # 控制器
│   │   │   ├── dto/            # 数据传输对象
│   │   │   ├── entity/         # 实体类
│   │   │   ├── exception/      # 异常处理
│   │   │   ├── mapper/         # 数据访问层
│   │   │   ├── security/       # 安全模块
│   │   │   └── service/        # 业务逻辑层
│   │   └── resources/
│   │       ├── application.yml  # 应用配置
│   │       └── sql/
│   │           └── init.sql     # 数据库初始化脚本
│   └── pom.xml
│
├── frontend/                    # 前端项目
│   ├── src/
│   │   ├── api/                 # API接口
│   │   ├── router/              # 路由配置
│   │   ├── store/               # 状态管理
│   │   ├── styles/              # 样式文件
│   │   ├── utils/               # 工具函数
│   │   ├── views/               # 页面组件
│   │   ├── App.vue
│   │   └── main.js
│   ├── public/
│   │   └── index.html
│   ├── package.json
│   └── vue.config.js
│
└── README.md
```

## 快速开始

### 环境要求
- JDK 8+
- Node.js 14+
- MySQL 8.0+
- Maven 3.6+

### 后端部署

1. **创建数据库并初始化数据**
```sql
-- 在MySQL中执行 backend/src/main/resources/sql/init.sql
mysql -u root -p < backend/src/main/resources/sql/init.sql
```

2. **修改数据库配置**
编辑 `backend/src/main/resources/application.yml`
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/student_management?useUnicode=true&characterEncoding=utf-8
    username: your_username
    password: your_password
```

3. **启动后端服务**
```bash
cd backend
mvn spring-boot:run
```
后端服务将在 http://localhost:8080 启动

### 前端部署

1. **安装依赖**
```bash
cd frontend
npm install
```

2. **启动开发服务器**
```bash
npm run serve
```
前端将在 http://localhost:3000 启动

3. **构建生产版本**
```bash
npm run build
```

## 默认账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 教师 | T2024001 | 123456 |
| 学生 | S2024001 | 123456 |

## API 接口

### 认证接口
- `POST /api/auth/login` - 登录
- `GET /api/auth/logout` - 退出

### 学生管理
- `GET /api/student/page` - 分页查询
- `POST /api/student` - 新增学生
- `PUT /api/student` - 修改学生
- `DELETE /api/student/{id}` - 删除学生
- `GET /api/student/export/list` - 导出学生列表
- `POST /api/student/import` - 导入学生数据

### 其他模块
班级、课程、成绩、考勤、奖惩等模块提供类似的CRUD接口。

## 许可证

MIT License
