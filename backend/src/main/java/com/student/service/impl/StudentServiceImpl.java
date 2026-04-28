package com.student.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.common.PageQuery;
import com.student.entity.ClassInfo;
import com.student.entity.Student;
import com.student.entity.User;
import com.student.exception.BusinessException;
import com.student.mapper.ClassInfoMapper;
import com.student.mapper.StudentMapper;
import com.student.mapper.UserMapper;
import com.student.service.StudentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentMapper studentMapper;
    private final ClassInfoMapper classInfoMapper;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final int EXPORT_MAX_SIZE = 10000;
    private static final String DEFAULT_STUDENT_PASSWORD = "123456";

    @Override
    public Page<Student> getPage(PageQuery pageQuery) {
        Page<Student> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        
        if (StrUtil.isNotBlank(pageQuery.getKeyword())) {
            String keyword = pageQuery.getKeyword();
            wrapper.and(w -> w
                    .like(Student::getStudentNo, keyword)
                    .or().like(Student::getName, keyword)
                    .or().like(Student::getPhone, keyword)
            );
        }
        wrapper.orderByDesc(Student::getCreateTime);
        
        return studentMapper.selectPage(page, wrapper);
    }

    @Override
    public Student getById(Long id) {
        return studentMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean save(Student student) {
        if (student.getClassId() != null) {
            ClassInfo classInfo = classInfoMapper.selectById(student.getClassId());
            if (classInfo != null) {
                student.setClassName(classInfo.getClassName());
            }
        }
        
        Student existing = studentMapper.selectOne(
                new LambdaQueryWrapper<Student>()
                        .eq(Student::getStudentNo, student.getStudentNo())
                        .eq(Student::getDeleted, 0)
        );
        if (existing != null) {
            throw new BusinessException("学号已存在：" + student.getStudentNo());
        }
        
        int result = studentMapper.insert(student);
        
        if (result > 0) {
            User existingUser = userMapper.selectOne(
                    new LambdaQueryWrapper<User>()
                            .eq(User::getUsername, student.getStudentNo())
            );
            if (existingUser == null) {
                User user = new User();
                user.setUsername(student.getStudentNo());
                user.setPassword(passwordEncoder.encode(DEFAULT_STUDENT_PASSWORD));
                user.setRole("STUDENT");
                user.setRelatedId(student.getId());
                userMapper.insert(user);
            } else {
                log.warn("用户账号已存在，跳过创建: {}", student.getStudentNo());
            }
            
            incrementClassStudentCount(student.getClassId());
        }
        
        return result > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateById(Student student) {
        Student existing = studentMapper.selectById(student.getId());
        if (existing == null) {
            throw new BusinessException("学生不存在");
        }
        
        Long oldClassId = existing.getClassId();
        Long newClassId = student.getClassId();
        
        if (newClassId != null && !newClassId.equals(oldClassId)) {
            ClassInfo classInfo = classInfoMapper.selectById(newClassId);
            if (classInfo != null) {
                student.setClassName(classInfo.getClassName());
            }
        }
        
        int result = studentMapper.updateById(student);
        
        if (result > 0 && !oldClassId.equals(newClassId)) {
            decrementClassStudentCount(oldClassId);
            incrementClassStudentCount(newClassId);
        }
        
        return result > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeById(Long id) {
        Student student = studentMapper.selectById(id);
        if (student == null) {
            return false;
        }
        
        int result = studentMapper.deleteById(id);
        
        if (result > 0) {
            userMapper.delete(new LambdaQueryWrapper<User>()
                    .eq(User::getRelatedId, id)
                    .eq(User::getRole, "STUDENT"));
            
            decrementClassStudentCount(student.getClassId());
        }
        
        return result > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeByIds(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return true;
        }
        
        List<Student> students = studentMapper.selectList(
                new LambdaQueryWrapper<Student>().in(Student::getId, ids)
        );
        
        int result = studentMapper.deleteBatchIds(ids);
        
        if (result > 0) {
            userMapper.delete(new LambdaQueryWrapper<User>()
                    .in(User::getRelatedId, ids)
                    .eq(User::getRole, "STUDENT"));
            
            for (Student student : students) {
                decrementClassStudentCount(student.getClassId());
            }
        }
        
        return result > 0;
    }

    @Override
    public void exportTemplate(HttpServletResponse response) {
        try (Workbook workbook = new XSSFWorkbook(); OutputStream out = response.getOutputStream()) {
            setResponseHeader(response, "学生信息导入模板.xlsx");
            
            Sheet sheet = workbook.createSheet("学生信息");
            
            Row headerRow = sheet.createRow(0);
            String[] headers = {"学号", "姓名", "性别(1男2女)", "出生日期(yyyy-MM-dd)", 
                    "身份证号", "手机号", "邮箱", "家庭住址", "班级编号", "入学日期(yyyy-MM-dd)"};
            
            CellStyle headerStyle = createHeaderStyle(workbook);
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 15 * 256);
            }
            
            workbook.write(out);
        } catch (IOException e) {
            throw new BusinessException("导出模板失败：" + e.getMessage());
        }
    }

    @Override
    public void exportList(HttpServletResponse response, PageQuery pageQuery) {
        PageQuery exportQuery = new PageQuery();
        exportQuery.setPageNum(1);
        exportQuery.setPageSize(EXPORT_MAX_SIZE);
        exportQuery.setKeyword(pageQuery.getKeyword());
        
        Page<Student> page = getPage(exportQuery);
        List<Student> list = page.getRecords();
        
        if (list.size() >= EXPORT_MAX_SIZE) {
            log.warn("导出数据量达到上限，仅导出前 {} 条", EXPORT_MAX_SIZE);
        }
        
        try (Workbook workbook = new XSSFWorkbook(); OutputStream out = response.getOutputStream()) {
            setResponseHeader(response, "学生信息列表.xlsx");
            
            Sheet sheet = workbook.createSheet("学生信息");
            
            Row headerRow = sheet.createRow(0);
            String[] headers = {"学号", "姓名", "性别", "出生日期", "身份证号", 
                    "手机号", "邮箱", "家庭住址", "班级", "状态", "入学日期"};
            
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dataStyle = createDataStyle(workbook);
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 15 * 256);
            }
            
            int rowNum = 1;
            for (Student student : list) {
                Row row = sheet.createRow(rowNum++);
                int colNum = 0;
                
                createCell(row, colNum++, student.getStudentNo(), dataStyle);
                createCell(row, colNum++, student.getName(), dataStyle);
                createCell(row, colNum++, student.getGender() != null ? (student.getGender() == 1 ? "男" : "女") : "", dataStyle);
                createCell(row, colNum++, student.getBirthday() != null ? student.getBirthday().format(DATE_FORMATTER) : "", dataStyle);
                createCell(row, colNum++, student.getIdCard(), dataStyle);
                createCell(row, colNum++, student.getPhone(), dataStyle);
                createCell(row, colNum++, student.getEmail(), dataStyle);
                createCell(row, colNum++, student.getAddress(), dataStyle);
                createCell(row, colNum++, student.getClassName(), dataStyle);
                createCell(row, colNum++, getStatusText(student.getStatus()), dataStyle);
                createCell(row, colNum++, student.getEnrollmentDate() != null ? student.getEnrollmentDate().format(DATE_FORMATTER) : "", dataStyle);
            }
            
            workbook.write(out);
        } catch (IOException e) {
            throw new BusinessException("导出失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<Student> importExcel(MultipartFile file) {
        List<Student> students = new ArrayList<>();
        List<String> duplicateNos = new ArrayList<>();
        
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                String studentNo = getCellValue(row.getCell(0));
                if (StrUtil.isBlank(studentNo)) continue;
                
                Student existing = studentMapper.selectOne(
                        new LambdaQueryWrapper<Student>()
                                .eq(Student::getStudentNo, studentNo)
                                .eq(Student::getDeleted, 0)
                );
                if (existing != null) {
                    duplicateNos.add(studentNo);
                    continue;
                }
                
                Student student = new Student();
                student.setStudentNo(studentNo);
                student.setName(getCellValue(row.getCell(1)));
                student.setGender(parseInteger(getCellValue(row.getCell(2))));
                student.setBirthday(parseDate(getCellValue(row.getCell(3))));
                student.setIdCard(getCellValue(row.getCell(4)));
                student.setPhone(getCellValue(row.getCell(5)));
                student.setEmail(getCellValue(row.getCell(6)));
                student.setAddress(getCellValue(row.getCell(7)));
                
                String classNo = getCellValue(row.getCell(8));
                if (StrUtil.isNotBlank(classNo)) {
                    ClassInfo classInfo = classInfoMapper.selectOne(
                            new LambdaQueryWrapper<ClassInfo>().eq(ClassInfo::getClassNo, classNo)
                    );
                    if (classInfo != null) {
                        student.setClassId(classInfo.getId());
                        student.setClassName(classInfo.getClassName());
                    }
                }
                
                student.setEnrollmentDate(parseDate(getCellValue(row.getCell(9))));
                student.setStatus(1);
                
                students.add(student);
            }
            
            for (Student student : students) {
                save(student);
            }
            
            if (!duplicateNos.isEmpty()) {
                log.warn("导入时跳过重复学号: {}", duplicateNos);
            }
            
        } catch (IOException e) {
            throw new BusinessException("导入失败：" + e.getMessage());
        }
        
        return students;
    }

    private void incrementClassStudentCount(Long classId) {
        if (classId == null) return;
        
        classInfoMapper.update(null,
                new LambdaUpdateWrapper<ClassInfo>()
                        .setSql("student_count = student_count + 1")
                        .eq(ClassInfo::getId, classId)
        );
    }

    private void decrementClassStudentCount(Long classId) {
        if (classId == null) return;
        
        classInfoMapper.update(null,
                new LambdaUpdateWrapper<ClassInfo>()
                        .setSql("student_count = GREATEST(0, student_count - 1)")
                        .eq(ClassInfo::getId, classId)
        );
    }

    private void setResponseHeader(HttpServletResponse response, String fileName) {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("UTF-8");
        try {
            String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.name()).replaceAll("\\+", "%20");
            response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + encodedFileName);
        } catch (Exception e) {
            response.setHeader("Content-Disposition", "attachment;filename=" + fileName);
        }
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        
        return style;
    }

    private CellStyle createDataStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    private void createCell(Row row, int col, String value, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value != null ? value : "");
        cell.setCellStyle(style);
    }

    private String getStatusText(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 1: return "在读";
            case 2: return "休学";
            case 3: return "退学";
            case 4: return "毕业";
            default: return "";
        }
    }

    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getLocalDateTimeCellValue().toLocalDate().format(DATE_FORMATTER);
                }
                return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            default:
                return "";
        }
    }

    private Integer parseInteger(String value) {
        if (StrUtil.isBlank(value)) return null;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private LocalDate parseDate(String value) {
        if (StrUtil.isBlank(value)) return null;
        try {
            return LocalDate.parse(value.trim(), DATE_FORMATTER);
        } catch (Exception e) {
            return null;
        }
    }
}
