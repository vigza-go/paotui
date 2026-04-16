package com.campus.runner.api.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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

    @Operation(summary = "创建任务")
    @PostMapping
    public Result<Long> createTask(@Valid @RequestBody TaskCreateDTO createDTO) {
        Long taskId = taskOrderService.createTask(createDTO);
        return Result.success(taskId);
    }

    @Operation(summary = "取消任务")
    @PostMapping("/{taskId}/cancel")
    public Result<Void> cancelTask(@PathVariable(name = "taskId") Long taskId, @RequestParam(name = "reason", required = false) String reason) {
        taskOrderService.cancelTask(taskId, reason);
        return Result.success();
    }

    @Operation(summary = "接单")
    @PostMapping("/{taskId}/accept")
    public Result<Void> acceptTask(@PathVariable(name = "taskId") Long taskId) {
        taskOrderService.acceptTask(taskId);
        return Result.success();
    }

    @Operation(summary = "取件")
    @PostMapping("/{taskId}/pickup")
    public Result<Void> pickupTask(@PathVariable(name = "taskId") Long taskId, @RequestParam(name = "pickupImage", required = false) String pickupImage) {
        taskOrderService.pickupTask(taskId, pickupImage);
        return Result.success();
    }

    @Operation(summary = "送达完成")
    @PostMapping("/{taskId}/complete")
    public Result<Void> completeTask(@PathVariable(name = "taskId") Long taskId, @RequestParam(name = "deliveryImage", required = false) String deliveryImage) {
        taskOrderService.completeTask(taskId, deliveryImage);
        return Result.success();
    }

    @Operation(summary = "确认收货")
    @PostMapping("/{taskId}/confirm")
    public Result<Void> confirmTask(@PathVariable(name = "taskId") Long taskId) {
        taskOrderService.confirmTask(taskId);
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