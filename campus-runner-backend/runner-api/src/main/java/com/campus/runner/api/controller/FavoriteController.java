package com.campus.runner.api.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.runner.common.annotation.RequireLogin;
import com.campus.runner.common.result.PageResult;
import com.campus.runner.common.result.Result;
import com.campus.runner.common.utils.UserContextHolder;
import com.campus.runner.service.service.FavoriteService;
import com.campus.runner.service.vo.TaskListVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "收藏管理", description = "任务收藏相关接口")
@RestController
@RequestMapping("/api/favorite")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @RequireLogin
    @Operation(summary = "添加收藏")
    @PostMapping("/{taskId}")
    public Result<Void> addFavorite(@PathVariable(name = "taskId") Long taskId) {
        Long userId = UserContextHolder.getUserId();
        favoriteService.addFavorite(userId, taskId);
        return Result.success();
    }

    @RequireLogin
    @Operation(summary = "取消收藏")
    @DeleteMapping("/{taskId}")
    public Result<Void> removeFavorite(@PathVariable(name = "taskId") Long taskId) {
        Long userId = UserContextHolder.getUserId();
        favoriteService.removeFavorite(userId, taskId);
        return Result.success();
    }

    @RequireLogin
    @Operation(summary = "检查是否收藏")
    @GetMapping("/{taskId}/check")
    public Result<Boolean> checkFavorite(@PathVariable(name = "taskId") Long taskId) {
        Long userId = UserContextHolder.getUserId();
        boolean isFavorite = favoriteService.isFavorite(userId, taskId);
        return Result.success(isFavorite);
    }

    @RequireLogin
    @Operation(summary = "获取我的收藏列表")
    @GetMapping("/list")
    public Result<PageResult<TaskListVO>> getMyFavorites(
            @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Long userId = UserContextHolder.getUserId();
        Page<TaskListVO> page = favoriteService.getMyFavorites(userId, pageNum, pageSize);
        return Result.success(PageResult.of(page));
    }
}
