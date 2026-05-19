package com.campus.runner.api.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.runner.common.annotation.RequireLogin;
import com.campus.runner.common.result.PageResult;
import com.campus.runner.common.result.Result;
import com.campus.runner.common.utils.UserContextHolder;
import com.campus.runner.service.dto.TaskCreateDTO;
import com.campus.runner.service.dto.TaskQueryDTO;
import com.campus.runner.service.service.TaskOrderService;
import com.campus.runner.service.vo.TaskDetailVO;
import com.campus.runner.service.vo.TaskListVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "任务管理", description = "任务发布、接单、查询相关接口")
@RestController
@RequestMapping("/api/task")
public class TaskController {

    @Autowired
    private TaskOrderService taskOrderService;

    @RequireLogin
    @Operation(summary = "创建任务")
    @PostMapping
    public Result<Long> createTask(@Valid @RequestBody TaskCreateDTO createDTO) {
        Long userId = UserContextHolder.getUserId();
        Long taskId = taskOrderService.createTask(createDTO, userId);
        return Result.success(taskId);
    }

    @RequireLogin
    @Operation(summary = "取消任务")
    @PostMapping("/{taskId}/cancel")
    public Result<Void> cancelTask(@PathVariable(name = "taskId") Long taskId, @RequestParam(name = "reason", required = false) String reason) {
        Long userId = UserContextHolder.getUserId();
        taskOrderService.cancelTask(taskId, userId, reason);
        return Result.success();
    }

    @RequireLogin
    @Operation(summary = "取消接单")
    @PostMapping("/{taskId}/cancel-accept")
    public Result<Void> cancelAccept(@PathVariable(name = "taskId") Long taskId) {
        Long userId = UserContextHolder.getUserId();
        taskOrderService.cancelAccept(taskId, userId);
        return Result.success();
    }

    @RequireLogin
    @Operation(summary = "接单")
    @PostMapping("/{taskId}/accept")
    public Result<Void> acceptTask(@PathVariable(name = "taskId") Long taskId) {
        Long userId = UserContextHolder.getUserId();
        taskOrderService.acceptTask(taskId, userId);
        return Result.success();
    }

    @RequireLogin
    @Operation(summary = "取件")
    @PostMapping("/{taskId}/pickup")
    public Result<Void> pickupTask(@PathVariable(name = "taskId") Long taskId, @RequestParam(name = "pickupImage", required = false) String pickupImage) {
        Long userId = UserContextHolder.getUserId();
        taskOrderService.pickupTask(taskId, userId, pickupImage);
        return Result.success();
    }

    @RequireLogin
    @Operation(summary = "送达完成")
    @PostMapping("/{taskId}/complete")
    public Result<Void> completeTask(@PathVariable(name = "taskId") Long taskId, @RequestParam(name = "deliveryImage", required = false) String deliveryImage) {
        Long userId = UserContextHolder.getUserId();
        taskOrderService.completeTask(taskId, userId, deliveryImage);
        return Result.success();
    }

    @RequireLogin
    @Operation(summary = "确认收货")
    @PostMapping("/{taskId}/confirm")
    public Result<Void> confirmTask(@PathVariable(name = "taskId") Long taskId) {
        Long userId = UserContextHolder.getUserId();
        taskOrderService.confirmTask(taskId, userId);
        return Result.success();
    }

    @Operation(summary = "查询任务列表")
    @GetMapping("/list")
    public Result<PageResult<TaskListVO>> queryTaskList(TaskQueryDTO queryDTO) {
        Page<TaskListVO> page = taskOrderService.queryTaskList(queryDTO);
        return Result.success(PageResult.of(page));
    }

    @Operation(summary = "获取任务详情")
    @GetMapping("/{taskId}")
    public Result<TaskDetailVO> getTaskDetail(@PathVariable(name = "taskId") Long taskId) {
        TaskDetailVO detail = taskOrderService.getTaskDetail(taskId);
        return Result.success(detail);
    }

    @RequireLogin
    @Operation(summary = "我发布的任务")
    @GetMapping("/my/published")
    public Result<PageResult<TaskListVO>> getMyPublishedTasks(
            @RequestParam(name = "status", required = false) Integer status,
            @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Long userId = UserContextHolder.getUserId();
        Page<TaskListVO> page = taskOrderService.getMyPublishedTasks(userId, status, pageNum, pageSize);
        return Result.success(PageResult.of(page));
    }

    @RequireLogin
    @Operation(summary = "我接的任务")
    @GetMapping("/my/accepted")
    public Result<PageResult<TaskListVO>> getMyAcceptedTasks(
            @RequestParam(name = "status", required = false) Integer status,
            @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Long userId = UserContextHolder.getUserId();
        Page<TaskListVO> page = taskOrderService.getMyAcceptedTasks(userId, status, pageNum, pageSize);
        return Result.success(PageResult.of(page));
    }
}