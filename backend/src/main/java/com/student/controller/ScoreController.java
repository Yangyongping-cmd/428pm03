package com.student.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.common.PageQuery;
import com.student.common.Result;
import com.student.entity.Score;
import com.student.service.ScoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/score")
@RequiredArgsConstructor
public class ScoreController {

    private final ScoreService scoreService;

    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Page<Score>> getPage(PageQuery pageQuery) {
        Page<Score> page = scoreService.getPage(pageQuery);
        return Result.success(page);
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT')")
    public Result<List<Score>> getByStudentId(@PathVariable Long studentId) {
        List<Score> list = scoreService.getByStudentId(studentId);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT')")
    public Result<Score> getById(@PathVariable Long id) {
        Score score = scoreService.getById(id);
        return Result.success(score);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Boolean> save(@Valid @RequestBody Score score) {
        boolean result = scoreService.save(score);
        return Result.success(result ? "添加成功" : "添加失败", result);
    }

    @PutMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Boolean> update(@Valid @RequestBody Score score) {
        boolean result = scoreService.updateById(score);
        return Result.success(result ? "修改成功" : "修改失败", result);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = scoreService.removeById(id);
        return Result.success(result ? "删除成功" : "删除失败", result);
    }

    @DeleteMapping("/batch")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        boolean result = scoreService.removeByIds(ids);
        return Result.success(result ? "批量删除成功" : "批量删除失败", result);
    }
}
