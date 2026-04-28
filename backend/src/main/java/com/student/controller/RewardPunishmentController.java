package com.student.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.common.PageQuery;
import com.student.common.Result;
import com.student.entity.RewardPunishment;
import com.student.service.RewardPunishmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/reward-punishment")
@RequiredArgsConstructor
public class RewardPunishmentController {

    private final RewardPunishmentService rewardPunishmentService;

    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Page<RewardPunishment>> getPage(PageQuery pageQuery) {
        Page<RewardPunishment> page = rewardPunishmentService.getPage(pageQuery);
        return Result.success(page);
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT')")
    public Result<List<RewardPunishment>> getByStudentId(@PathVariable Long studentId) {
        List<RewardPunishment> list = rewardPunishmentService.getByStudentId(studentId);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT')")
    public Result<RewardPunishment> getById(@PathVariable Long id) {
        RewardPunishment rewardPunishment = rewardPunishmentService.getById(id);
        return Result.success(rewardPunishment);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Boolean> save(@Valid @RequestBody RewardPunishment rewardPunishment) {
        boolean result = rewardPunishmentService.save(rewardPunishment);
        return Result.success(result ? "添加成功" : "添加失败", result);
    }

    @PutMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Boolean> update(@Valid @RequestBody RewardPunishment rewardPunishment) {
        boolean result = rewardPunishmentService.updateById(rewardPunishment);
        return Result.success(result ? "修改成功" : "修改失败", result);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = rewardPunishmentService.removeById(id);
        return Result.success(result ? "删除成功" : "删除失败", result);
    }

    @DeleteMapping("/batch")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        boolean result = rewardPunishmentService.removeByIds(ids);
        return Result.success(result ? "批量删除成功" : "批量删除失败", result);
    }
}
