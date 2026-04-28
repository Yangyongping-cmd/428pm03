package com.student.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.common.PageQuery;
import com.student.entity.ClassInfo;

import java.util.List;

public interface ClassInfoService {
    Page<ClassInfo> getPage(PageQuery pageQuery);
    ClassInfo getById(Long id);
    boolean save(ClassInfo classInfo);
    boolean updateById(ClassInfo classInfo);
    boolean removeById(Long id);
    boolean removeByIds(List<Long> ids);
    List<ClassInfo> getAll();
}
