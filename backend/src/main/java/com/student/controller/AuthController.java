package com.student.controller;

import com.student.common.Result;
import com.student.dto.LoginDTO;
import com.student.dto.LoginVO;
import com.student.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        LoginVO loginVO = authService.login(loginDTO);
        return Result.success("登录成功", loginVO);
    }

    @GetMapping("/logout")
    public Result<Void> logout() {
        return Result.success("退出登录成功");
    }
}
