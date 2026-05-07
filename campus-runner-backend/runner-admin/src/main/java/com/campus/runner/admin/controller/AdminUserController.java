package com.campus.runner.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.runner.common.result.PageResult;
import com.campus.runner.common.result.Result;
import com.campus.runner.service.entity.User;
import com.campus.runner.service.mapper.UserMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "用户管理", description = "后台用户管理接口")
@RestController
@RequestMapping("/admin/user")
public class AdminUserController {

    @Autowired
    private UserMapper userMapper;

    @Operation(summary = "用户列表")
    @GetMapping("/list")
    public Result<PageResult<User>> list(
            @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "status", required = false) Integer status,
            @RequestParam(name = "authStatus", required = false) Integer authStatus) {

        Page<User> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(User::getNickname, keyword)
                    .or().like(User::getPhone, keyword)
                    .or().like(User::getUserNo, keyword));
        }

        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }

        if (authStatus != null) {
            wrapper.eq(User::getAuthStatus, authStatus);
        }

        wrapper.orderByDesc(User::getCreateTime);

        Page<User> userPage = userMapper.selectPage(page, wrapper);
        return Result.success(PageResult.of(userPage));
    }

    @Operation(summary = "用户详情")
    @GetMapping("/{id}")
    public Result<User> detail(@PathVariable(name = "id") Long id) {
        User user = userMapper.selectById(id);
        return Result.success(user);
    }

    @Operation(summary = "封禁用户")
    @PostMapping("/{id}/ban")
    public Result<Void> ban(@PathVariable(name = "id") Long id) {
        User user = new User();
        user.setId(id);
        user.setStatus(0);
        userMapper.updateById(user);
        return Result.success();
    }

    @Operation(summary = "解封用户")
    @PostMapping("/{id}/unban")
    public Result<Void> unban(@PathVariable(name = "id") Long id) {
        User user = new User();
        user.setId(id);
        user.setStatus(1);
        userMapper.updateById(user);
        return Result.success();
    }
}