package com.student.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.common.PageQuery;
import com.student.entity.Score;

import java.util.List;

public interface ScoreService {
    Page<Score> getPage(PageQuery pageQuery);
    Score getById(Long id);
    boolean save(Score score);
    boolean updateById(Score score);
    boolean removeById(Long id);
    boolean removeByIds(List<Long> ids);
    List<Score> getByStudentId(Long studentId);
}
