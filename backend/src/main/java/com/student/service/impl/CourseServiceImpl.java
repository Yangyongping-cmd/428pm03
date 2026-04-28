package com.student.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.common.PageQuery;
import com.student.entity.Course;
import com.student.entity.Teacher;
import com.student.mapper.CourseMapper;
import com.student.mapper.TeacherMapper;
import com.student.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseMapper courseMapper;
    private final TeacherMapper teacherMapper;

    @Override
    public Page<Course> getPage(PageQuery pageQuery) {
        Page<Course> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        
        if (StrUtil.isNotBlank(pageQuery.getKeyword())) {
            String keyword = pageQuery.getKeyword();
            wrapper.and(w -> w
                    .like(Course::getCourseNo, keyword)
                    .or().like(Course::getCourseName, keyword)
            );
        }
        wrapper.orderByDesc(Course::getCreateTime);
        
        return courseMapper.selectPage(page, wrapper);
    }

    @Override
    public Course getById(Long id) {
        return courseMapper.selectById(id);
    }

    @Override
    public boolean save(Course course) {
        if (course.getTeacherId() != null) {
            Teacher teacher = teacherMapper.selectById(course.getTeacherId());
            if (teacher != null) {
                course.setTeacherName(teacher.getName());
            }
        }
        return courseMapper.insert(course) > 0;
    }

    @Override
    public boolean updateById(Course course) {
        if (course.getTeacherId() != null) {
            Teacher teacher = teacherMapper.selectById(course.getTeacherId());
            if (teacher != null) {
                course.setTeacherName(teacher.getName());
            }
        }
        return courseMapper.updateById(course) > 0;
    }

    @Override
    public boolean removeById(Long id) {
        return courseMapper.deleteById(id) > 0;
    }

    @Override
    public boolean removeByIds(List<Long> ids) {
        return courseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public List<Course> getAll() {
        return courseMapper.selectList(
                new LambdaQueryWrapper<Course>()
                        .eq(Course::getStatus, 1)
                        .eq(Course::getDeleted, 0)
                        .orderByAsc(Course::getCourseNo)
        );
    }
}
