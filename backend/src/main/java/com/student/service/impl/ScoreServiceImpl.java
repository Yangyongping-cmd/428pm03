package com.student.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.common.PageQuery;
import com.student.entity.Score;
import com.student.mapper.ScoreMapper;
import com.student.service.ScoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ScoreServiceImpl implements ScoreService {

    private final ScoreMapper scoreMapper;

    @Override
    public Page<Score> getPage(PageQuery pageQuery) {
        Page<Score> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        
        if (StrUtil.isNotBlank(pageQuery.getKeyword())) {
            String keyword = pageQuery.getKeyword();
            wrapper.and(w -> w
                    .like(Score::getStudentNo, keyword)
                    .or().like(Score::getStudentName, keyword)
                    .or().like(Score::getCourseName, keyword)
            );
        }
        wrapper.orderByDesc(Score::getCreateTime);
        
        return scoreMapper.selectPage(page, wrapper);
    }

    @Override
    public Score getById(Long id) {
        return scoreMapper.selectById(id);
    }

    @Override
    public boolean save(Score score) {
        calculateTotalAndGrade(score);
        return scoreMapper.insert(score) > 0;
    }

    @Override
    public boolean updateById(Score score) {
        calculateTotalAndGrade(score);
        return scoreMapper.updateById(score) > 0;
    }

    @Override
    public boolean removeById(Long id) {
        return scoreMapper.deleteById(id) > 0;
    }

    @Override
    public boolean removeByIds(List<Long> ids) {
        return scoreMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public List<Score> getByStudentId(Long studentId) {
        return scoreMapper.selectList(
                new LambdaQueryWrapper<Score>()
                        .eq(Score::getStudentId, studentId)
                        .eq(Score::getDeleted, 0)
                        .orderByDesc(Score::getSemester)
        );
    }

    private void calculateTotalAndGrade(Score score) {
        BigDecimal usualScore = score.getUsualScore() != null ? score.getUsualScore() : BigDecimal.ZERO;
        BigDecimal examScore = score.getExamScore() != null ? score.getExamScore() : BigDecimal.ZERO;
        
        BigDecimal totalScore = usualScore.multiply(new BigDecimal("0.3"))
                .add(examScore.multiply(new BigDecimal("0.7")));
        score.setTotalScore(totalScore);
        
        if (totalScore.compareTo(new BigDecimal("90")) >= 0) {
            score.setGrade("优秀");
        } else if (totalScore.compareTo(new BigDecimal("80")) >= 0) {
            score.setGrade("良好");
        } else if (totalScore.compareTo(new BigDecimal("70")) >= 0) {
            score.setGrade("中等");
        } else if (totalScore.compareTo(new BigDecimal("60")) >= 0) {
            score.setGrade("及格");
        } else {
            score.setGrade("不及格");
        }
    }
}
