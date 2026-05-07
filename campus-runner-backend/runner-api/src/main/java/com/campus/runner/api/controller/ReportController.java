package com.campus.runner.api.controller;

import com.campus.runner.common.annotation.RequireLogin;
import com.campus.runner.common.result.Result;
import com.campus.runner.common.utils.UserContextHolder;
import com.campus.runner.service.dto.ReportCreateDTO;
import com.campus.runner.service.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "举报管理", description = "用户举报相关接口")
@RestController
@RequestMapping("/api/report")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @RequireLogin
    @Operation(summary = "提交举报")
    @PostMapping
    public Result<Void> createReport(@Valid @RequestBody ReportCreateDTO dto) {
        Long userId = UserContextHolder.getUserId();
        reportService.createReport(dto, userId);
        return Result.success();
    }
}
