package com.student.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.common.PageQuery;
import com.student.common.Result;
import com.student.entity.Course;
import com.student.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/course")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Page<Course>> getPage(PageQuery pageQuery) {
        Page<Course> page = courseService.getPage(pageQuery);
        return Result.success(page);
    }

    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<List<Course>> getAll() {
        List<Course> list = courseService.getAll();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT')")
    public Result<Course> getById(@PathVariable Long id) {
        Course course = courseService.getById(id);
        return Result.success(course);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> save(@Valid @RequestBody Course course) {
        boolean result = courseService.save(course);
        return Result.success(result ? "添加成功" : "添加失败", result);
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> update(@Valid @RequestBody Course course) {
        boolean result = courseService.updateById(course);
        return Result.success(result ? "修改成功" : "修改失败", result);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = courseService.removeById(id);
        return Result.success(result ? "删除成功" : "删除失败", result);
    }

    @DeleteMapping("/batch")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        boolean result = courseService.removeByIds(ids);
        return Result.success(result ? "批量删除成功" : "批量删除失败", result);
    }
}
