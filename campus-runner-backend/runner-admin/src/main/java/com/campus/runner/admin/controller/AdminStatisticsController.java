package com.campus.runner.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.runner.common.result.Result;
import com.campus.runner.common.utils.PasswordUtils;
import com.campus.runner.common.utils.JwtUtils;
import com.campus.runner.service.entity.SysAdmin;
import com.campus.runner.service.entity.TaskCategory;
import com.campus.runner.service.entity.TaskOrder;
import com.campus.runner.service.entity.User;
import com.campus.runner.service.mapper.SysAdminMapper;
import com.campus.runner.service.mapper.TaskCategoryMapper;
import com.campus.runner.service.mapper.TaskOrderMapper;
import com.campus.runner.service.mapper.UserMapper;
import com.campus.runner.service.mapper.WalletMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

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

    @Autowired
    private TaskCategoryMapper categoryMapper;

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

    @Operation(summary = "趋势数据")
    @GetMapping("/trend")
    public Result<Map<String, Object>> trend(@RequestParam(name = "days", defaultValue = "7") Integer days) {
        Map<String, Object> data = new HashMap<>();
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");

        // 生成日期列表
        List<String> dateLabels = new ArrayList<>();
        for (int i = days - 1; i >= 0; i--) {
            dateLabels.add(now.minusDays(i).format(formatter));
        }

        // 订单趋势数据
        List<Integer> orderTrends = new ArrayList<>();
        List<BigDecimal> revenueTrends = new ArrayList<>();
        for (int i = days - 1; i >= 0; i--) {
            LocalDateTime start = now.minusDays(i).withHour(0).withMinute(0).withSecond(0);
            LocalDateTime end = now.minusDays(i).withHour(23).withMinute(59).withSecond(59);

            // 每日订单数量（所有状态的订单）
            Long orderCount = orderMapper.selectCount(
                    new LambdaQueryWrapper<TaskOrder>()
                            .ge(TaskOrder::getCreateTime, start)
                            .le(TaskOrder::getCreateTime, end)
            );
            orderTrends.add(orderCount.intValue());

            // 每日平台收入（status=4已完成的订单的platform_fee）
            BigDecimal revenue = orderMapper.selectList(
                    new LambdaQueryWrapper<TaskOrder>()
                            .ge(TaskOrder::getCreateTime, start)
                            .le(TaskOrder::getCreateTime, end)
                            .eq(TaskOrder::getStatus, 4)
            ).stream()
                    .map(TaskOrder::getPlatformFee)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            revenueTrends.add(revenue);
        }
        data.put("orderTrends", orderTrends);
        data.put("revenueTrends", revenueTrends);

        // 用户增长趋势
        List<Integer> userTrends = new ArrayList<>();
        for (int i = days - 1; i >= 0; i--) {
            LocalDateTime start = now.minusDays(i).withHour(0).withMinute(0).withSecond(0);
            LocalDateTime end = now.minusDays(i).withHour(23).withMinute(59).withSecond(59);

            Long userCount = userMapper.selectCount(
                    new LambdaQueryWrapper<User>()
                            .ge(User::getCreateTime, start)
                            .le(User::getCreateTime, end)
            );
            userTrends.add(userCount.intValue());
        }
        data.put("userTrends", userTrends);
        data.put("dateLabels", dateLabels);

        // 任务分类占比
        List<TaskCategory> categories = categoryMapper.selectList(
                new LambdaQueryWrapper<TaskCategory>()
                        .eq(TaskCategory::getStatus, 1)
                        .orderByAsc(TaskCategory::getSortOrder)
        );

        List<Map<String, Object>> categoryStats = new ArrayList<>();
        for (TaskCategory category : categories) {
            Long count = orderMapper.selectCount(
                    new LambdaQueryWrapper<TaskOrder>()
                            .eq(TaskOrder::getCategoryId, category.getId())
            );
            Map<String, Object> catStat = new HashMap<>();
            catStat.put("name", category.getName());
            catStat.put("value", count.intValue());
            categoryStats.add(catStat);
        }
        data.put("categoryStats", categoryStats);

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
