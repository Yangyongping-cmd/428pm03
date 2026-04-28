package com.student.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.common.PageQuery;
import com.student.common.Result;
import com.student.entity.Attendance;
import com.student.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Page<Attendance>> getPage(PageQuery pageQuery) {
        Page<Attendance> page = attendanceService.getPage(pageQuery);
        return Result.success(page);
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT')")
    public Result<List<Attendance>> getByStudentId(@PathVariable Long studentId) {
        List<Attendance> list = attendanceService.getByStudentId(studentId);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT')")
    public Result<Attendance> getById(@PathVariable Long id) {
        Attendance attendance = attendanceService.getById(id);
        return Result.success(attendance);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Boolean> save(@Valid @RequestBody Attendance attendance) {
        boolean result = attendanceService.save(attendance);
        return Result.success(result ? "添加成功" : "添加失败", result);
    }

    @PutMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Boolean> update(@Valid @RequestBody Attendance attendance) {
        boolean result = attendanceService.updateById(attendance);
        return Result.success(result ? "修改成功" : "修改失败", result);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = attendanceService.removeById(id);
        return Result.success(result ? "删除成功" : "删除失败", result);
    }

    @DeleteMapping("/batch")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        boolean result = attendanceService.removeByIds(ids);
        return Result.success(result ? "批量删除成功" : "批量删除失败", result);
    }
}
