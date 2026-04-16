package com.campus.runner.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.runner.common.result.PageResult;
import com.campus.runner.common.result.Result;
import com.campus.runner.service.entity.ReportAppeal;
import com.campus.runner.service.mapper.ReportAppealMapper;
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
        ReportAppeal report = new ReportAppeal();
        report.setId(id);
        report.setStatus(2);
        report.setHandleResult(result);
        report.setHandleTime(LocalDateTime.now());
        reportAppealMapper.updateById(report);
        return Result.success();
    }

    @Operation(summary = "驳回")
    @PostMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable(name = "id") Long id, @RequestParam(name = "result") String result) {
        ReportAppeal report = new ReportAppeal();
        report.setId(id);
        report.setStatus(3);
        report.setHandleResult(result);
        report.setHandleTime(LocalDateTime.now());
        reportAppealMapper.updateById(report);
        return Result.success();
    }
}