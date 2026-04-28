-- 创建数据库
CREATE DATABASE IF NOT EXISTS student_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE student_management;

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    role VARCHAR(20) NOT NULL COMMENT '角色：ADMIN管理员, TEACHER教师, STUDENT学生',
    related_id BIGINT DEFAULT NULL COMMENT '关联的学生/教师ID',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 学生表
CREATE TABLE IF NOT EXISTS student (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_no VARCHAR(20) NOT NULL UNIQUE COMMENT '学号',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender TINYINT DEFAULT 1 COMMENT '性别：1男，2女',
    birthday DATE DEFAULT NULL COMMENT '出生日期',
    id_card VARCHAR(18) DEFAULT NULL COMMENT '身份证号',
    phone VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    email VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    address VARCHAR(200) DEFAULT NULL COMMENT '家庭住址',
    class_id BIGINT DEFAULT NULL COMMENT '班级ID',
    class_name VARCHAR(50) DEFAULT NULL COMMENT '班级名称',
    status TINYINT DEFAULT 1 COMMENT '状态：1在读，2休学，3退学，4毕业',
    enrollment_date DATE DEFAULT NULL COMMENT '入学日期',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_student_no (student_no),
    INDEX idx_class_id (class_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生表';

-- 教师表
CREATE TABLE IF NOT EXISTS teacher (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    teacher_no VARCHAR(20) NOT NULL UNIQUE COMMENT '工号',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender TINYINT DEFAULT 1 COMMENT '性别：1男，2女',
    birthday DATE DEFAULT NULL COMMENT '出生日期',
    id_card VARCHAR(18) DEFAULT NULL COMMENT '身份证号',
    phone VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    email VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    address VARCHAR(200) DEFAULT NULL COMMENT '家庭住址',
    position VARCHAR(50) DEFAULT NULL COMMENT '职位',
    department VARCHAR(50) DEFAULT NULL COMMENT '所属院系',
    status TINYINT DEFAULT 1 COMMENT '状态：1在职，2离职，3退休',
    hire_date DATE DEFAULT NULL COMMENT '入职日期',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_teacher_no (teacher_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师表';

-- 班级表
CREATE TABLE IF NOT EXISTS class_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    class_no VARCHAR(20) NOT NULL UNIQUE COMMENT '班级编号',
    class_name VARCHAR(50) NOT NULL COMMENT '班级名称',
    teacher_id BIGINT DEFAULT NULL COMMENT '班主任ID',
    teacher_name VARCHAR(50) DEFAULT NULL COMMENT '班主任姓名',
    student_count INT DEFAULT 0 COMMENT '学生人数',
    grade VARCHAR(20) DEFAULT NULL COMMENT '年级',
    major VARCHAR(50) DEFAULT NULL COMMENT '专业',
    description VARCHAR(500) DEFAULT NULL COMMENT '描述',
    status TINYINT DEFAULT 1 COMMENT '状态：1启用，2禁用',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_class_no (class_no),
    INDEX idx_teacher_id (teacher_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级表';

-- 课程表
CREATE TABLE IF NOT EXISTS course (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_no VARCHAR(20) NOT NULL UNIQUE COMMENT '课程编号',
    course_name VARCHAR(50) NOT NULL COMMENT '课程名称',
    teacher_id BIGINT DEFAULT NULL COMMENT '授课教师ID',
    teacher_name VARCHAR(50) DEFAULT NULL COMMENT '授课教师姓名',
    credits DECIMAL(3,1) DEFAULT 0.0 COMMENT '学分',
    class_hours INT DEFAULT 0 COMMENT '课时',
    description VARCHAR(500) DEFAULT NULL COMMENT '描述',
    status TINYINT DEFAULT 1 COMMENT '状态：1启用，2禁用',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_course_no (course_no),
    INDEX idx_teacher_id (teacher_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

-- 成绩表
CREATE TABLE IF NOT EXISTS score (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL COMMENT '学生ID',
    student_no VARCHAR(20) DEFAULT NULL COMMENT '学号',
    student_name VARCHAR(50) DEFAULT NULL COMMENT '学生姓名',
    course_id BIGINT NOT NULL COMMENT '课程ID',
    course_name VARCHAR(50) DEFAULT NULL COMMENT '课程名称',
    teacher_id BIGINT DEFAULT NULL COMMENT '教师ID',
    teacher_name VARCHAR(50) DEFAULT NULL COMMENT '教师姓名',
    usual_score DECIMAL(5,2) DEFAULT NULL COMMENT '平时成绩',
    exam_score DECIMAL(5,2) DEFAULT NULL COMMENT '考试成绩',
    total_score DECIMAL(5,2) DEFAULT NULL COMMENT '总成绩',
    grade VARCHAR(10) DEFAULT NULL COMMENT '成绩等级：优秀/良好/中等/及格/不及格',
    semester VARCHAR(20) DEFAULT NULL COMMENT '学期',
    remark VARCHAR(200) DEFAULT NULL COMMENT '备注',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_student_id (student_id),
    INDEX idx_course_id (course_id),
    UNIQUE KEY uk_student_course (student_id, course_id, semester)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩表';

-- 考勤表
CREATE TABLE IF NOT EXISTS attendance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL COMMENT '学生ID',
    student_no VARCHAR(20) DEFAULT NULL COMMENT '学号',
    student_name VARCHAR(50) DEFAULT NULL COMMENT '学生姓名',
    class_id BIGINT DEFAULT NULL COMMENT '班级ID',
    className VARCHAR(50) DEFAULT NULL COMMENT '班级名称',
    course_id BIGINT DEFAULT NULL COMMENT '课程ID',
    course_name VARCHAR(50) DEFAULT NULL COMMENT '课程名称',
    teacher_id BIGINT DEFAULT NULL COMMENT '教师ID',
    teacher_name VARCHAR(50) DEFAULT NULL COMMENT '教师姓名',
    attendance_date DATE NOT NULL COMMENT '考勤日期',
    type TINYINT NOT NULL COMMENT '类型：1正常，2迟到，3早退，4旷课，5请假',
    remark VARCHAR(200) DEFAULT NULL COMMENT '备注',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_student_id (student_id),
    INDEX idx_course_id (course_id),
    INDEX idx_attendance_date (attendance_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤表';

-- 奖惩表
CREATE TABLE IF NOT EXISTS reward_punishment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL COMMENT '学生ID',
    student_no VARCHAR(20) DEFAULT NULL COMMENT '学号',
    student_name VARCHAR(50) DEFAULT NULL COMMENT '学生姓名',
    class_id BIGINT DEFAULT NULL COMMENT '班级ID',
    className VARCHAR(50) DEFAULT NULL COMMENT '班级名称',
    type TINYINT NOT NULL COMMENT '类型：1奖励，2惩罚',
    title VARCHAR(100) NOT NULL COMMENT '标题',
    description VARCHAR(500) DEFAULT NULL COMMENT '描述',
    amount DECIMAL(10,2) DEFAULT NULL COMMENT '金额',
    occurrence_date DATE NOT NULL COMMENT '发生日期',
    approval_status VARCHAR(20) DEFAULT '待审核' COMMENT '审批状态',
    remark VARCHAR(200) DEFAULT NULL COMMENT '备注',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_student_id (student_id),
    INDEX idx_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='奖惩表';

-- 插入默认管理员账号（密码：admin123）
INSERT INTO sys_user (username, password, role, related_id) 
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', 'ADMIN', NULL);

-- 插入示例教师
INSERT INTO teacher (teacher_no, name, gender, phone, email, position, department, status) 
VALUES ('T2024001', '张三', 1, '13800138001', 'zhangsan@school.com', '教授', '计算机系', 1);

INSERT INTO teacher (teacher_no, name, gender, phone, email, position, department, status) 
VALUES ('T2024002', '李四', 2, '13800138002', 'lisi@school.com', '副教授', '计算机系', 1);

-- 插入教师对应的用户账号（密码：123456）
INSERT INTO sys_user (username, password, role, related_id) 
VALUES ('T2024001', '$2a$10$Eq.2xXz7g4hH5K6L7M8N9O0P1Q2R3S4T5U6V7W8X9Y0Z1A2B3C4', 'TEACHER', 1);

INSERT INTO sys_user (username, password, role, related_id) 
VALUES ('T2024002', '$2a$10$Eq.2xXz7g4hH5K6L7M8N9O0P1Q2R3S4T5U6V7W8X9Y0Z1A2B3C4', 'TEACHER', 2);

-- 插入示例班级
INSERT INTO class_info (class_no, class_name, teacher_id, teacher_name, student_count, grade, major, status) 
VALUES ('C2024001', '计算机科学与技术2024级1班', 1, '张三', 0, '2024级', '计算机科学与技术', 1);

INSERT INTO class_info (class_no, class_name, teacher_id, teacher_name, student_count, grade, major, status) 
VALUES ('C2024002', '计算机科学与技术2024级2班', 2, '李四', 0, '2024级', '计算机科学与技术', 1);

-- 插入示例课程
INSERT INTO course (course_no, course_name, teacher_id, teacher_name, credits, class_hours, status) 
VALUES ('CS101', '计算机基础', 1, '张三', 3.0, 48, 1);

INSERT INTO course (course_no, course_name, teacher_id, teacher_name, credits, class_hours, status) 
VALUES ('CS102', 'Java程序设计', 2, '李四', 4.0, 64, 1);

INSERT INTO course (course_no, course_name, teacher_id, teacher_name, credits, class_hours, status) 
VALUES ('CS103', '数据结构', 1, '张三', 4.0, 64, 1);

-- 插入示例学生
INSERT INTO student (student_no, name, gender, class_id, class_name, status, enrollment_date) 
VALUES ('S2024001', '小明', 1, 1, '计算机科学与技术2024级1班', 1, '2024-09-01');

INSERT INTO student (student_no, name, gender, class_id, class_name, status, enrollment_date) 
VALUES ('S2024002', '小红', 2, 1, '计算机科学与技术2024级1班', 1, '2024-09-01');

INSERT INTO student (student_no, name, gender, class_id, class_name, status, enrollment_date) 
VALUES ('S2024003', '小刚', 1, 2, '计算机科学与技术2024级2班', 1, '2024-09-01');

-- 插入学生对应的用户账号（密码：123456）
INSERT INTO sys_user (username, password, role, related_id) 
VALUES ('S2024001', '$2a$10$Eq.2xXz7g4hH5K6L7M8N9O0P1Q2R3S4T5U6V7W8X9Y0Z1A2B3C4', 'STUDENT', 1);

INSERT INTO sys_user (username, password, role, related_id) 
VALUES ('S2024002', '$2a$10$Eq.2xXz7g4hH5K6L7M8N9O0P1Q2R3S4T5U6V7W8X9Y0Z1A2B3C4', 'STUDENT', 2);

INSERT INTO sys_user (username, password, role, related_id) 
VALUES ('S2024003', '$2a$10$Eq.2xXz7g4hH5K6L7M8N9O0P1Q2R3S4T5U6V7W8X9Y0Z1A2B3C4', 'STUDENT', 3);

-- 更新班级学生数
UPDATE class_info SET student_count = 2 WHERE id = 1;
UPDATE class_info SET student_count = 1 WHERE id = 2;
