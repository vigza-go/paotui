package com.campus.runner.api.controller;

import com.campus.runner.common.result.Result;
import com.campus.runner.service.dto.LoginDTO;
import com.campus.runner.service.dto.RegisterDTO;
import com.campus.runner.service.dto.UserUpdateDTO;
import com.campus.runner.service.service.UserService;
import com.campus.runner.service.vo.LoginVO;
import com.campus.runner.service.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "用户认证", description = "用户登录、注册、认证相关接口")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        LoginVO loginVO = userService.login(loginDTO);
        return Result.success(loginVO);
    }

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO registerDTO) {
        userService.register(registerDTO);
        return Result.success();
    }

    @Operation(summary = "发送短信验证码")
    @PostMapping("/sms/code")
    public Result<Void> sendSmsCode(@RequestParam("phone") String phone) {
        userService.sendSmsCode(phone);
        return Result.success();
    }

    @Operation(summary = "微信登录")
    @PostMapping("/wechat/login")
    public Result<LoginVO> wechatLogin(@RequestParam("code") String code) {
        LoginVO loginVO = userService.loginByWechat(code);
        return Result.success(loginVO);
    }

    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }
}
