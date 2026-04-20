package com.campus.runner.admin.controller;

import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.runner.common.result.Result;
import com.campus.runner.service.entity.TaskOrder;
import com.campus.runner.service.entity.User;
import com.campus.runner.service.mapper.TaskOrderMapper;
import com.campus.runner.service.mapper.UserMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Tag(name = "数据导出", description = "后台数据导出接口")
@RestController
@RequestMapping("/admin/export")
public class AdminExportController {

    @Autowired
    private TaskOrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Operation(summary = "导出订单数据")
    @GetMapping("/orders")
    public void exportOrders(HttpServletResponse response,
                            @RequestParam(name = "status", required = false) Integer status) throws IOException {
        LambdaQueryWrapper<TaskOrder> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(TaskOrder::getStatus, status);
        }
        wrapper.orderByDesc(TaskOrder::getCreateTime);
        List<TaskOrder> orders = orderMapper.selectList(wrapper);

        List<List<Object>> rows = new ArrayList<>();
        rows.add(List.of("订单号", "标题", "发布者ID", "接单者ID", "状态", "赏金", "实际收入", "平台手续费", "创建时间", "完成时间"));

        for (TaskOrder order : orders) {
            rows.add(List.of(
                    order.getOrderNo(),
                    order.getTitle(),
                    order.getPublisherId(),
                    order.getRunnerId() != null ? order.getRunnerId().toString() : "",
                    getStatusDesc(order.getStatus()),
                    order.getReward().toString(),
                    order.getActualAmount().toString(),
                    order.getPlatformFee().toString(),
                    order.getCreateTime() != null ? order.getCreateTime().toString() : "",
                    order.getCompleteTime() != null ? order.getCompleteTime().toString() : ""
            ));
        }

        ExcelWriter writer = ExcelUtil.getWriter(true);
        writer.write(rows, true);

        response.setContentType("application/vnd.openxmlformats-officedocument.sspreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("订单数据", StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".xlsx");

        writer.flush(response.getOutputStream());
        writer.close();
    }

    @Operation(summary = "导出用户数据")
    @GetMapping("/users")
    public void exportUsers(HttpServletResponse response) throws IOException {
        List<User> users = userMapper.selectList(new LambdaQueryWrapper<User>().orderByDesc(User::getCreateTime));

        List<List<Object>> rows = new ArrayList<>();
        rows.add(List.of("用户ID", "学号", "昵称", "手机号", "身份类型", "信用分", "信用等级", "认证状态", "注册时间"));

        for (User user : users) {
            rows.add(List.of(
                    user.getId(),
                    user.getUserNo() != null ? user.getUserNo() : "",
                    user.getNickname() != null ? user.getNickname() : "",
                    user.getPhone() != null ? user.getPhone() : "",
                    user.getUserType() == 1 ? "学生" : "教职工",
                    user.getCreditScore() != null ? user.getCreditScore().toString() : "0",
                    user.getCreditLevel() != null ? user.getCreditLevel().toString() : "1",
                    user.getAuthStatus() != null && user.getAuthStatus() == 1 ? "已认证" : "未认证",
                    user.getCreateTime() != null ? user.getCreateTime().toString() : ""
            ));
        }

        ExcelWriter writer = ExcelUtil.getWriter(true);
        writer.write(rows, true);

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("用户数据", StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".xlsx");

        writer.flush(response.getOutputStream());
        writer.close();
    }

    private String getStatusDesc(Integer status) {
        if (status == null) return "未知";
        return switch (status) {
            case 0 -> "待接单";
            case 1 -> "已接单";
            case 2 -> "进行中";
            case 3 -> "待确认";
            case 4 -> "已完成";
            case 5 -> "已取消";
            default -> "未知";
        };
    }
}
