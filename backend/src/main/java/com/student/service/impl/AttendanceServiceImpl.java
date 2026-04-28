package com.student.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.common.PageQuery;
import com.student.entity.Attendance;
import com.student.mapper.AttendanceMapper;
import com.student.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceMapper attendanceMapper;

    @Override
    public Page<Attendance> getPage(PageQuery pageQuery) {
        Page<Attendance> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<Attendance> wrapper = new LambdaQueryWrapper<>();
        
        if (StrUtil.isNotBlank(pageQuery.getKeyword())) {
            String keyword = pageQuery.getKeyword();
            wrapper.and(w -> w
                    .like(Attendance::getStudentNo, keyword)
                    .or().like(Attendance::getStudentName, keyword)
                    .or().like(Attendance::getCourseName, keyword)
            );
        }
        wrapper.orderByDesc(Attendance::getAttendanceDate)
                .orderByDesc(Attendance::getCreateTime);
        
        return attendanceMapper.selectPage(page, wrapper);
    }

    @Override
    public Attendance getById(Long id) {
        return attendanceMapper.selectById(id);
    }

    @Override
    public boolean save(Attendance attendance) {
        return attendanceMapper.insert(attendance) > 0;
    }

    @Override
    public boolean updateById(Attendance attendance) {
        return attendanceMapper.updateById(attendance) > 0;
    }

    @Override
    public boolean removeById(Long id) {
        return attendanceMapper.deleteById(id) > 0;
    }

    @Override
    public boolean removeByIds(List<Long> ids) {
        return attendanceMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public List<Attendance> getByStudentId(Long studentId) {
        return attendanceMapper.selectList(
                new LambdaQueryWrapper<Attendance>()
                        .eq(Attendance::getStudentId, studentId)
                        .eq(Attendance::getDeleted, 0)
                        .orderByDesc(Attendance::getAttendanceDate)
        );
    }
}
