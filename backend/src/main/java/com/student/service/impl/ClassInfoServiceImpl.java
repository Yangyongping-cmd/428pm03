package com.student.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.common.PageQuery;
import com.student.entity.ClassInfo;
import com.student.entity.Teacher;
import com.student.exception.BusinessException;
import com.student.mapper.ClassInfoMapper;
import com.student.mapper.TeacherMapper;
import com.student.service.ClassInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClassInfoServiceImpl implements ClassInfoService {

    private final ClassInfoMapper classInfoMapper;
    private final TeacherMapper teacherMapper;

    @Override
    public Page<ClassInfo> getPage(PageQuery pageQuery) {
        Page<ClassInfo> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<ClassInfo> wrapper = new LambdaQueryWrapper<>();
        
        if (StrUtil.isNotBlank(pageQuery.getKeyword())) {
            String keyword = pageQuery.getKeyword();
            wrapper.and(w -> w
                    .like(ClassInfo::getClassNo, keyword)
                    .or().like(ClassInfo::getClassName, keyword)
            );
        }
        wrapper.orderByDesc(ClassInfo::getCreateTime);
        
        return classInfoMapper.selectPage(page, wrapper);
    }

    @Override
    public ClassInfo getById(Long id) {
        return classInfoMapper.selectById(id);
    }

    @Override
    public boolean save(ClassInfo classInfo) {
        if (classInfo.getTeacherId() != null) {
            Teacher teacher = teacherMapper.selectById(classInfo.getTeacherId());
            if (teacher != null) {
                classInfo.setTeacherName(teacher.getName());
            }
        }
        return classInfoMapper.insert(classInfo) > 0;
    }

    @Override
    public boolean updateById(ClassInfo classInfo) {
        if (classInfo.getTeacherId() != null) {
            Teacher teacher = teacherMapper.selectById(classInfo.getTeacherId());
            if (teacher != null) {
                classInfo.setTeacherName(teacher.getName());
            }
        }
        return classInfoMapper.updateById(classInfo) > 0;
    }

    @Override
    public boolean removeById(Long id) {
        ClassInfo classInfo = classInfoMapper.selectById(id);
        if (classInfo != null && classInfo.getStudentCount() > 0) {
            throw new BusinessException("该班级还有学生，无法删除");
        }
        return classInfoMapper.deleteById(id) > 0;
    }

    @Override
    public boolean removeByIds(List<Long> ids) {
        for (Long id : ids) {
            removeById(id);
        }
        return true;
    }

    @Override
    public List<ClassInfo> getAll() {
        return classInfoMapper.selectList(
                new LambdaQueryWrapper<ClassInfo>()
                        .eq(ClassInfo::getStatus, 1)
                        .eq(ClassInfo::getDeleted, 0)
                        .orderByAsc(ClassInfo::getClassNo)
        );
    }
}
