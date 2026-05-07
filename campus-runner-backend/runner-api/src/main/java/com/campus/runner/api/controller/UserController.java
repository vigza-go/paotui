package com.campus.runner.api.controller;

import com.campus.runner.common.annotation.RequireLogin;
import com.campus.runner.common.result.Result;
import com.campus.runner.common.utils.UserContextHolder;
import com.campus.runner.service.dto.UserAuthApplyDTO;
import com.campus.runner.service.dto.UserUpdateDTO;
import com.campus.runner.service.service.UserAuthService;
import com.campus.runner.service.service.UserService;
import com.campus.runner.service.vo.UserAuthVO;
import com.campus.runner.service.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "用户管理", description = "用户信息管理接口")
@RestController
@RequestMapping("/api/user")
@RequireLogin
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserAuthService userAuthService;

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/current")
    public Result<UserVO> getCurrentUser() {
        UserVO userVO = userService.getCurrentUser();
        return Result.success(userVO);
    }

    @Operation(summary = "获取用户信息")
    @GetMapping("/{userId}")
    public Result<UserVO> getUserById(@PathVariable(name = "userId") Long userId) {
        UserVO userVO = userService.getUserById(userId);
        return Result.success(userVO);
    }

    @Operation(summary = "更新用户信息")
    @PutMapping
    public Result<Void> updateUser(@Valid @RequestBody UserUpdateDTO updateDTO) {
        userService.updateUser(updateDTO);
        return Result.success();
    }

    @Operation(summary = "修改密码")
    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestParam("oldPassword") String oldPassword, 
                                        @RequestParam("newPassword") String newPassword) {
        userService.updatePassword(oldPassword, newPassword);
        return Result.success();
    }

    @Operation(summary = "修改手机号")
    @PutMapping("/phone")
    public Result<Void> updatePhone(@RequestParam("phone") String phone,
                                     @RequestParam("code") String code) {
        userService.updatePhone(phone, code);
        return Result.success();
    }

    @Operation(summary = "申请身份认证")
    @PostMapping("/auth/apply")
    public Result<Void> applyAuth(@Valid @RequestBody UserAuthApplyDTO applyDTO) {
        Long userId = UserContextHolder.getUserId();
        userAuthService.applyAuth(applyDTO, userId);
        return Result.success();
    }

    @Operation(summary = "获取我的认证信息")
    @GetMapping("/auth/info")
    public Result<UserAuthVO> getMyAuthInfo() {
        Long userId = UserContextHolder.getUserId();
        UserAuthVO authInfo = userAuthService.getMyAuthInfo(userId);
        return Result.success(authInfo);
    }
}
