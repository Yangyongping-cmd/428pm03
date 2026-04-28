package com.student.service.impl;

import com.student.dto.LoginDTO;
import com.student.dto.LoginVO;
import com.student.entity.Student;
import com.student.entity.Teacher;
import com.student.entity.User;
import com.student.mapper.StudentMapper;
import com.student.mapper.TeacherMapper;
import com.student.security.CustomUserDetails;
import com.student.security.JwtTokenUtil;
import com.student.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtil jwtTokenUtil;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword())
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        User user = userDetails.getUser();

        String token = jwtTokenUtil.generateToken(user.getUsername(), user.getRole());

        LoginVO loginVO = new LoginVO();
        loginVO.setUserId(user.getId());
        loginVO.setUsername(user.getUsername());
        loginVO.setRole(user.getRole());
        loginVO.setToken(token);
        loginVO.setRelatedId(user.getRelatedId());

        String name = getUserName(user);
        loginVO.setName(name);

        log.info("用户登录成功: username={}, role={}", user.getUsername(), user.getRole());
        return loginVO;
    }

    private String getUserName(User user) {
        if (user.getRelatedId() == null) {
            return user.getUsername();
        }
        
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
