package com.student.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.common.PageQuery;
import com.student.common.Result;
import com.student.entity.ClassInfo;
import com.student.service.ClassInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/class")
@RequiredArgsConstructor
public class ClassInfoController {

    private final ClassInfoService classInfoService;

    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Page<ClassInfo>> getPage(PageQuery pageQuery) {
        Page<ClassInfo> page = classInfoService.getPage(pageQuery);
        return Result.success(page);
    }

    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<List<ClassInfo>> getAll() {
        List<ClassInfo> list = classInfoService.getAll();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<ClassInfo> getById(@PathVariable Long id) {
        ClassInfo classInfo = classInfoService.getById(id);
        return Result.success(classInfo);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> save(@Valid @RequestBody ClassInfo classInfo) {
        boolean result = classInfoService.save(classInfo);
        return Result.success(result ? "添加成功" : "添加失败", result);
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> update(@Valid @RequestBody ClassInfo classInfo) {
        boolean result = classInfoService.updateById(classInfo);
        return Result.success(result ? "修改成功" : "修改失败", result);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = classInfoService.removeById(id);
        return Result.success(result ? "删除成功" : "删除失败", result);
    }

    @DeleteMapping("/batch")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        boolean result = classInfoService.removeByIds(ids);
        return Result.success(result ? "批量删除成功" : "批量删除失败", result);
    }
}
