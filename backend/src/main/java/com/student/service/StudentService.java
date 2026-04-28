package com.student.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.common.PageQuery;
import com.student.entity.Student;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

public interface StudentService {
    Page<Student> getPage(PageQuery pageQuery);
    Student getById(Long id);
    boolean save(Student student);
    boolean updateById(Student student);
    boolean removeById(Long id);
    boolean removeByIds(List<Long> ids);
    void exportTemplate(HttpServletResponse response);
    void exportList(HttpServletResponse response, PageQuery pageQuery);
    List<Student> importExcel(MultipartFile file);
}
