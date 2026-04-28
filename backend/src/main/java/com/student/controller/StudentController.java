package com.student.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.common.PageQuery;
import com.student.common.Result;
import com.student.entity.Student;
import com.student.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Page<Student>> getPage(PageQuery pageQuery) {
        Page<Student> page = studentService.getPage(pageQuery);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT')")
    public Result<Student> getById(@PathVariable Long id) {
        Student student = studentService.getById(id);
        return Result.success(student);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Boolean> save(@Valid @RequestBody Student student) {
        boolean result = studentService.save(student);
        return Result.success(result ? "添加成功" : "添加失败", result);
    }

    @PutMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Boolean> update(@Valid @RequestBody Student student) {
        boolean result = studentService.updateById(student);
        return Result.success(result ? "修改成功" : "修改失败", result);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = studentService.removeById(id);
        return Result.success(result ? "删除成功" : "删除失败", result);
    }

    @DeleteMapping("/batch")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        boolean result = studentService.removeByIds(ids);
        return Result.success(result ? "批量删除成功" : "批量删除失败", result);
    }

    @GetMapping("/export/template")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public void exportTemplate(HttpServletResponse response) {
        studentService.exportTemplate(response);
    }

    @GetMapping("/export/list")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public void exportList(HttpServletResponse response, PageQuery pageQuery) {
        studentService.exportList(response, pageQuery);
    }

    @PostMapping("/import")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Integer> importExcel(@RequestParam("file") MultipartFile file) {
        List<Student> students = studentService.importExcel(file);
        return Result.success("导入成功，共导入" + students.size() + "条记录", students.size());
    }
}
