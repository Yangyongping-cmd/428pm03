package com.student.service;

import com.student.dto.LoginDTO;
import com.student.dto.LoginVO;

public interface AuthService {
    LoginVO login(LoginDTO loginDTO);
}
