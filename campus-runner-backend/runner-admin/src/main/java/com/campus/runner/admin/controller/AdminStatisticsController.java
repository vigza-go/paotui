package com.campus.runner.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.runner.common.result.Result;
import com.campus.runner.common.utils.PasswordUtils;
import com.campus.runner.common.utils.JwtUtils;
import com.campus.runner.service.entity.SysAdmin;
import com.campus.runner.service.mapper.SysAdminMapper;
import com.campus.runner.service.mapper.TaskOrderMapper;
import com.campus.runner.service.mapper.UserMapper;
import com.campus.runner.service.mapper.WalletMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Tag(name = "数据统计", description = "后台数据统计接口")
@RestController
@RequestMapping("/admin/statistics")
public class AdminStatisticsController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private TaskOrderMapper orderMapper;

    @Autowired
    private WalletMapper walletMapper;

    @Autowired
    private SysAdminMapper adminMapper;

    @Autowired
    private JwtUtils jwtUtils;

    @Operation(summary = "概览数据")
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        Map<String, Object> data = new HashMap<>();

        Long totalUsers = userMapper.selectCount(
                new LambdaQueryWrapper<com.campus.runner.service.entity.User>()
                        .eq(com.campus.runner.service.entity.User::getStatus, 1)
        );
        data.put("totalUsers", totalUsers);

        Long totalOrders = orderMapper.selectCount(null);
        data.put("totalOrders", totalOrders);

        Long pendingOrders = orderMapper.selectCount(
                new LambdaQueryWrapper<com.campus.runner.service.entity.TaskOrder>()
                        .eq(com.campus.runner.service.entity.TaskOrder::getStatus, 0)
        );
        data.put("pendingOrders", pendingOrders);

        Long completedOrders = orderMapper.selectCount(
                new LambdaQueryWrapper<com.campus.runner.service.entity.TaskOrder>()
                        .eq(com.campus.runner.service.entity.TaskOrder::getStatus, 4)
        );
        data.put("completedOrders", completedOrders);

        return Result.success(data);
    }

    @Operation(summary = "管理员登录")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginData) {
        String username = loginData.get("username");
        String password = loginData.get("password");
        SysAdmin admin = adminMapper.selectOne(
                new LambdaQueryWrapper<SysAdmin>()
                        .eq(SysAdmin::getUsername, username)
                        .eq(SysAdmin::getStatus, 1)
        );

        if (admin == null) {
            return Result.failed("用户名或密码错误");
        }

        // 验证密码
        if (!PasswordUtils.matches(password, admin.getPassword())) {
            return Result.failed("用户名或密码错误");
        }

        // 生成 token
        String token = jwtUtils.generateToken(admin.getId(), admin.getUsername());

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("adminId", admin.getId());
        data.put("username", admin.getUsername());
        data.put("realName", admin.getRealName());
        data.put("role", admin.getRole());

        return Result.success(data);
    }
}
