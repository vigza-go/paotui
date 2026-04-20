package com.campus.runner.api.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.runner.common.annotation.RequireLogin;
import com.campus.runner.common.result.PageResult;
import com.campus.runner.common.result.Result;
import com.campus.runner.common.utils.UserContextHolder;
import com.campus.runner.service.service.NotificationService;
import com.campus.runner.service.vo.NotificationVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "通知管理", description = "站内通知相关接口")
@RestController
@RequestMapping("/api/notification")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @RequireLogin
    @Operation(summary = "获取我的通知列表")
    @GetMapping("/list")
    public Result<PageResult<NotificationVO>> getMyNotifications(
            @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Long userId = UserContextHolder.getUserId();
        Page<NotificationVO> page = notificationService.getUserNotifications(userId, pageNum, pageSize);
        return Result.success(PageResult.of(page));
    }

    @RequireLogin
    @Operation(summary = "标记通知为已读")
    @PostMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable(name = "id") Long id) {
        Long userId = UserContextHolder.getUserId();
        notificationService.markAsRead(id, userId);
        return Result.success();
    }

    @RequireLogin
    @Operation(summary = "标记所有通知为已读")
    @PostMapping("/read-all")
    public Result<Void> markAllAsRead() {
        Long userId = UserContextHolder.getUserId();
        notificationService.markAllAsRead(userId);
        return Result.success();
    }
}
