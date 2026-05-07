package com.campus.runner.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.runner.common.result.PageResult;
import com.campus.runner.common.result.Result;
import com.campus.runner.service.entity.ReportAppeal;
import com.campus.runner.service.entity.User;
import com.campus.runner.service.mapper.ReportAppealMapper;
import com.campus.runner.service.mapper.UserMapper;
import com.campus.runner.service.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Tag(name = "举报申诉管理", description = "后台举报申诉管理接口")
@RestController
@RequestMapping("/admin/report")
public class AdminReportController {

    @Autowired
    private ReportAppealMapper reportAppealMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private NotificationService notificationService;

    // 举报类型：0-用户举报，1-订单举报
    private static final int REPORT_TYPE_USER = 0;
    private static final int REPORT_TYPE_ORDER = 1;

    // 严重违规次数阈值，达到后自动封禁
    private static final int SEVERE_VIOLATION_THRESHOLD = 3;

    @Operation(summary = "举报申诉列表")
    @GetMapping("/list")
    public Result<PageResult<ReportAppeal>> list(
            @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(name = "type", required = false) Integer type,
            @RequestParam(name = "status", required = false) Integer status) {

        Page<ReportAppeal> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ReportAppeal> wrapper = new LambdaQueryWrapper<>();

        if (type != null) {
            wrapper.eq(ReportAppeal::getType, type);
        }

        if (status != null) {
            wrapper.eq(ReportAppeal::getStatus, status);
        }

        wrapper.orderByDesc(ReportAppeal::getCreateTime);

        Page<ReportAppeal> reportPage = reportAppealMapper.selectPage(page, wrapper);
        return Result.success(PageResult.of(reportPage));
    }

    @Operation(summary = "处理举报申诉")
    @PostMapping("/{id}/handle")
    public Result<Void> handle(@PathVariable(name = "id") Long id, @RequestParam(name = "result") String result) {
        ReportAppeal report = reportAppealMapper.selectById(id);
        if (report == null) {
            return Result.failed("举报不存在");
        }

        // 更新举报状态
        report.setStatus(2);
        report.setHandleResult(result);
        report.setHandleTime(LocalDateTime.now());
        reportAppealMapper.updateById(report);

        // 对被举报人进行惩罚
        if (report.getReportedId() != null) {
            User reportedUser = userMapper.selectById(report.getReportedId());
            if (reportedUser != null) {
                // 扣除信用分
                int newCreditScore = Math.max(0, reportedUser.getCreditScore() - 10);

                // 判断是否严重违规（信用分低于40分视为严重违规）
                boolean isSevereViolation = newCreditScore < 40;

                // 更新用户信用分和等级
                int newLevel = 1;
                if (newCreditScore >= 180) newLevel = 5;
                else if (newCreditScore >= 150) newLevel = 4;
                else if (newCreditScore >= 120) newLevel = 3;
                else if (newCreditScore >= 90) newLevel = 2;

                User updateUser = new User();
                updateUser.setId(reportedUser.getId());
                updateUser.setCreditScore(newCreditScore);
                updateUser.setCreditLevel(newLevel);

                // 严重违规或累计严重违规次数达到阈值时封禁账号
                if (isSevereViolation) {
                    // 检查该用户的历史严重违规次数
                    Long severeViolationCount = reportAppealMapper.selectCount(
                            new LambdaQueryWrapper<ReportAppeal>()
                                    .eq(ReportAppeal::getReportedId, report.getReportedId())
                                    .eq(ReportAppeal::getStatus, 2)
                    );
                    if (severeViolationCount >= SEVERE_VIOLATION_THRESHOLD - 1) {
                        updateUser.setStatus(0); // 封禁账号
                    }
                }

                userMapper.updateById(updateUser);
            }
        }

        // 通知举报人：举报已被处理
        notificationService.sendNotification(
                report.getReporterId(),
                1,
                "您的举报已被处理",
                "您举报的问题已处理完毕，处理结果：" + result,
                String.valueOf(report.getId())
        );

        return Result.success();
    }

    @Operation(summary = "驳回")
    @PostMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable(name = "id") Long id, @RequestParam(name = "result") String result) {
        ReportAppeal report = reportAppealMapper.selectById(id);
        if (report == null) {
            return Result.failed("举报不存在");
        }

        report.setStatus(3);
        report.setHandleResult(result);
        report.setHandleTime(LocalDateTime.now());
        reportAppealMapper.updateById(report);

        // 通知举报人：举报被驳回
        notificationService.sendNotification(
                report.getReporterId(),
                1,
                "您的举报已被驳回",
                "您举报的问题未被采纳，驳回原因：" + result,
                String.valueOf(report.getId())
        );

        return Result.success();
    }
}