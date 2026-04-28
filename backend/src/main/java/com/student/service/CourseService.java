package com.student.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.common.PageQuery;
import com.student.entity.Course;

import java.util.List;

public interface CourseService {
    Page<Course> getPage(PageQuery pageQuery);
    Course getById(Long id);
    boolean save(Course course);
    boolean updateById(Course course);
    boolean removeById(Long id);
    boolean removeByIds(List<Long> ids);
    List<Course> getAll();
}
