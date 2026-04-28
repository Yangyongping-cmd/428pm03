package com.student.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.student.dto.LoginDTO;
import com.student.dto.LoginVO;
import com.student.entity.Student;
import com.student.entity.Teacher;
import com.student.entity.User;
import com.student.exception.BusinessException;
import com.student.mapper.StudentMapper;
import com.student.mapper.TeacherMapper;
import com.student.mapper.UserMapper;
import com.student.security.JwtTokenUtil;
import com.student.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtil jwtTokenUtil;
    private final UserMapper userMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword())
        );

        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, loginDTO.getUsername())
        );

        String token = jwtTokenUtil.generateToken(user.getUsername(), user.getRole());

        LoginVO loginVO = new LoginVO();
        loginVO.setUserId(user.getId());
        loginVO.setUsername(user.getUsername());
        loginVO.setRole(user.getRole());
        loginVO.setToken(token);
        loginVO.setRelatedId(user.getRelatedId());

        String name = getUserName(user);
        loginVO.setName(name);

        return loginVO;
    }

    private String getUserName(User user) {
        if ("STUDENT".equals(user.getRole())) {
            Student student = studentMapper.selectById(user.getRelatedId());
            return student != null ? student.getName() : user.getUsername();
        } else if ("TEACHER".equals(user.getRole())) {
            Teacher teacher = teacherMapper.selectById(user.getRelatedId());
            return teacher != null ? teacher.getName() : user.getUsername();
        }
        return user.getUsername();
    }
}
