package com.student.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.student.entity.*;
import com.student.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final TeacherMapper teacherMapper;
    private final StudentMapper studentMapper;
    private final ClassInfoMapper classInfoMapper;
    private final CourseMapper courseMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(String... args) {
        log.info("=========================================");
        log.info("    开发环境 - 初始化测试数据中...");
        log.info("=========================================");

        try {
            initAdmin();
            initTeachers();
            initClasses();
            initCourses();
            initStudents();
            
            log.info("测试数据初始化完成！");
            log.info("默认账号：");
            log.info("  管理员: admin / admin123");
            log.info("  教师: T2024001 / 123456");
            log.info("  学生: S2024001 / 123456");
            log.info("=========================================");
            
        } catch (Exception e) {
            log.warn("数据初始化跳过（可能已存在）: {}", e.getMessage());
        }
    }

    private void initAdmin() {
        if (userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, "admin")) > 0) {
            log.info("管理员账号已存在，跳过");
            return;
        }

        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole("ADMIN");
        admin.setRelatedId(null);
        userMapper.insert(admin);
        log.info("创建管理员账号: admin / admin123");
    }

    private void initTeachers() {
        if (teacherMapper.selectCount(null) > 0) {
            log.info("教师数据已存在，跳过");
            return;
        }

        Teacher teacher1 = new Teacher();
        teacher1.setTeacherNo("T2024001");
        teacher1.setName("张三");
        teacher1.setGender(1);
        teacher1.setPhone("13800138001");
        teacher1.setEmail("zhangsan@school.com");
        teacher1.setPosition("教授");
        teacher1.setDepartment("计算机系");
        teacher1.setStatus(1);
        teacher1.setHireDate(LocalDate.of(2010, 7, 1));
        teacherMapper.insert(teacher1);

        Teacher teacher2 = new Teacher();
        teacher2.setTeacherNo("T2024002");
        teacher2.setName("李四");
        teacher2.setGender(2);
        teacher2.setPhone("13800138002");
        teacher2.setEmail("lisi@school.com");
        teacher2.setPosition("副教授");
        teacher2.setDepartment("计算机系");
        teacher2.setStatus(1);
        teacher2.setHireDate(LocalDate.of(2015, 7, 1));
        teacherMapper.insert(teacher2);

        User user1 = new User();
        user1.setUsername("T2024001");
        user1.setPassword(passwordEncoder.encode("123456"));
        user1.setRole("TEACHER");
        user1.setRelatedId(teacher1.getId());
        userMapper.insert(user1);

        User user2 = new User();
        user2.setUsername("T2024002");
        user2.setPassword(passwordEncoder.encode("123456"));
        user2.setRole("TEACHER");
        user2.setRelatedId(teacher2.getId());
        userMapper.insert(user2);

        log.info("创建教师账号: T2024001, T2024002 / 123456");
    }

    private void initClasses() {
        if (classInfoMapper.selectCount(null) > 0) {
            log.info("班级数据已存在，跳过");
            return;
        }

        ClassInfo class1 = new ClassInfo();
        class1.setClassNo("C2024001");
        class1.setClassName("计算机科学与技术2024级1班");
        class1.setGrade("2024级");
        class1.setMajor("计算机科学与技术");
        class1.setStatus(1);
        class1.setStudentCount(0);
        classInfoMapper.insert(class1);

        ClassInfo class2 = new ClassInfo();
        class2.setClassNo("C2024002");
        class2.setClassName("计算机科学与技术2024级2班");
        class2.setGrade("2024级");
        class2.setMajor("计算机科学与技术");
        class2.setStatus(1);
        class2.setStudentCount(0);
        classInfoMapper.insert(class2);

        log.info("创建班级: C2024001, C2024002");
    }

    private void initCourses() {
        if (courseMapper.selectCount(null) > 0) {
            log.info("课程数据已存在，跳过");
            return;
        }

        Course course1 = new Course();
        course1.setCourseNo("CS101");
        course1.setCourseName("计算机基础");
        course1.setCredits(new java.math.BigDecimal("3.0"));
        course1.setClassHours(48);
        course1.setStatus(1);
        courseMapper.insert(course1);

        Course course2 = new Course();
        course2.setCourseNo("CS102");
        course2.setCourseName("Java程序设计");
        course2.setCredits(new java.math.BigDecimal("4.0"));
        course2.setClassHours(64);
        course2.setStatus(1);
        courseMapper.insert(course2);

        Course course3 = new Course();
        course3.setCourseNo("CS103");
        course3.setCourseName("数据结构");
        course3.setCredits(new java.math.BigDecimal("4.0"));
        course3.setClassHours(64);
        course3.setStatus(1);
        courseMapper.insert(course3);

        log.info("创建课程: CS101, CS102, CS103");
    }

    private void initStudents() {
        if (studentMapper.selectCount(null) > 0) {
            log.info("学生数据已存在，跳过");
            return;
        }

        ClassInfo class1 = classInfoMapper.selectOne(
                new LambdaQueryWrapper<ClassInfo>().eq(ClassInfo::getClassNo, "C2024001")
        );
        ClassInfo class2 = classInfoMapper.selectOne(
                new LambdaQueryWrapper<ClassInfo>().eq(ClassInfo::getClassNo, "C2024002")
        );

        Student student1 = new Student();
        student1.setStudentNo("S2024001");
        student1.setName("小明");
        student1.setGender(1);
        student1.setClassId(class1 != null ? class1.getId() : null);
        student1.setClassName(class1 != null ? class1.getClassName() : null);
        student1.setStatus(1);
        student1.setEnrollmentDate(LocalDate.of(2024, 9, 1));
        studentMapper.insert(student1);

        Student student2 = new Student();
        student2.setStudentNo("S2024002");
        student2.setName("小红");
        student2.setGender(2);
        student2.setClassId(class1 != null ? class1.getId() : null);
        student2.setClassName(class1 != null ? class1.getClassName() : null);
        student2.setStatus(1);
        student2.setEnrollmentDate(LocalDate.of(2024, 9, 1));
        studentMapper.insert(student2);

        Student student3 = new Student();
        student3.setStudentNo("S2024003");
        student3.setName("小刚");
        student3.setGender(1);
        student3.setClassId(class2 != null ? class2.getId() : null);
        student3.setClassName(class2 != null ? class2.getClassName() : null);
        student3.setStatus(1);
        student3.setEnrollmentDate(LocalDate.of(2024, 9, 1));
        studentMapper.insert(student3);

        User user1 = new User();
        user1.setUsername("S2024001");
        user1.setPassword(passwordEncoder.encode("123456"));
        user1.setRole("STUDENT");
        user1.setRelatedId(student1.getId());
        userMapper.insert(user1);

        User user2 = new User();
        user2.setUsername("S2024002");
        user2.setPassword(passwordEncoder.encode("123456"));
        user2.setRole("STUDENT");
        user2.setRelatedId(student2.getId());
        userMapper.insert(user2);

        User user3 = new User();
        user3.setUsername("S2024003");
        user3.setPassword(passwordEncoder.encode("123456"));
        user3.setRole("STUDENT");
        user3.setRelatedId(student3.getId());
        userMapper.insert(user3);

        if (class1 != null) {
            class1.setStudentCount(2);
            classInfoMapper.updateById(class1);
        }
        if (class2 != null) {
            class2.setStudentCount(1);
            classInfoMapper.updateById(class2);
        }

        log.info("创建学生账号: S2024001, S2024002, S2024003 / 123456");
    }
}
