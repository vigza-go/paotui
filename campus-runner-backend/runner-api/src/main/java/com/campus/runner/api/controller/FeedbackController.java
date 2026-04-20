package com.campus.runner.api.controller;

import com.campus.runner.common.annotation.RequireLogin;
import com.campus.runner.common.result.Result;
import com.campus.runner.common.utils.UserContextHolder;
import com.campus.runner.service.dto.FeedbackCreateDTO;
import com.campus.runner.service.service.FeedbackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "反馈管理", description = "用户反馈相关接口")
@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @RequireLogin
    @Operation(summary = "提交反馈")
    @PostMapping
    public Result<Void> createFeedback(@Valid @RequestBody FeedbackCreateDTO dto) {
        Long userId = UserContextHolder.getUserId();
        feedbackService.createFeedback(dto, userId);
        return Result.success();
    }
}
