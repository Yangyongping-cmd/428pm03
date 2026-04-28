package com.student.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.common.PageQuery;
import com.student.entity.Attendance;

import java.util.List;

public interface AttendanceService {
    Page<Attendance> getPage(PageQuery pageQuery);
    Attendance getById(Long id);
    boolean save(Attendance attendance);
    boolean updateById(Attendance attendance);
    boolean removeById(Long id);
    boolean removeByIds(List<Long> ids);
    List<Attendance> getByStudentId(Long studentId);
}
