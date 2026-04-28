package com.student.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.common.PageQuery;
import com.student.entity.RewardPunishment;
import com.student.mapper.RewardPunishmentMapper;
import com.student.service.RewardPunishmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RewardPunishmentServiceImpl implements RewardPunishmentService {

    private final RewardPunishmentMapper rewardPunishmentMapper;

    @Override
    public Page<RewardPunishment> getPage(PageQuery pageQuery) {
        Page<RewardPunishment> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<RewardPunishment> wrapper = new LambdaQueryWrapper<>();
        
        if (StrUtil.isNotBlank(pageQuery.getKeyword())) {
            String keyword = pageQuery.getKeyword();
            wrapper.and(w -> w
                    .like(RewardPunishment::getStudentNo, keyword)
                    .or().like(RewardPunishment::getStudentName, keyword)
                    .or().like(RewardPunishment::getTitle, keyword)
            );
        }
        wrapper.orderByDesc(RewardPunishment::getOccurrenceDate)
                .orderByDesc(RewardPunishment::getCreateTime);
        
        return rewardPunishmentMapper.selectPage(page, wrapper);
    }

    @Override
    public RewardPunishment getById(Long id) {
        return rewardPunishmentMapper.selectById(id);
    }

    @Override
    public boolean save(RewardPunishment rewardPunishment) {
        return rewardPunishmentMapper.insert(rewardPunishment) > 0;
    }

    @Override
    public boolean updateById(RewardPunishment rewardPunishment) {
        return rewardPunishmentMapper.updateById(rewardPunishment) > 0;
    }

    @Override
    public boolean removeById(Long id) {
        return rewardPunishmentMapper.deleteById(id) > 0;
    }

    @Override
    public boolean removeByIds(List<Long> ids) {
        return rewardPunishmentMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public List<RewardPunishment> getByStudentId(Long studentId) {
        return rewardPunishmentMapper.selectList(
                new LambdaQueryWrapper<RewardPunishment>()
                        .eq(RewardPunishment::getStudentId, studentId)
                        .eq(RewardPunishment::getDeleted, 0)
                        .orderByDesc(RewardPunishment::getOccurrenceDate)
        );
    }
}
