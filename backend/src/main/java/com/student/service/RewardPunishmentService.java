package com.student.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.common.PageQuery;
import com.student.entity.RewardPunishment;

import java.util.List;

public interface RewardPunishmentService {
    Page<RewardPunishment> getPage(PageQuery pageQuery);
    RewardPunishment getById(Long id);
    boolean save(RewardPunishment rewardPunishment);
    boolean updateById(RewardPunishment rewardPunishment);
    boolean removeById(Long id);
    boolean removeByIds(List<Long> ids);
    List<RewardPunishment> getByStudentId(Long studentId);
}
