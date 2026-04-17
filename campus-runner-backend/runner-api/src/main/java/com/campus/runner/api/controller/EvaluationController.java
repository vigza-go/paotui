package com.campus.runner.api.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.runner.common.annotation.RequireLogin;
import com.campus.runner.common.result.PageResult;
import com.campus.runner.common.result.Result;
import com.campus.runner.common.utils.UserContextHolder;
import com.campus.runner.service.dto.EvaluationDTO;
import com.campus.runner.service.service.EvaluationService;
import com.campus.runner.service.vo.EvaluationVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "评价管理", description = "订单评价相关接口")
@RestController
@RequestMapping("/api/evaluation")
public class EvaluationController {

    @Autowired
    private EvaluationService evaluationService;

    @RequireLogin
    @Operation(summary = "提交评价")
    @PostMapping
    public Result<Void> evaluate(@Valid @RequestBody EvaluationDTO evaluationDTO) {
        Long userId = UserContextHolder.getUserId();
        evaluationService.evaluate(evaluationDTO, userId);
        return Result.success();
    }

    @Operation(summary = "获取订单评价")
    @GetMapping("/order/{orderId}")
    public Result<EvaluationVO> getByOrder(@PathVariable(name = "orderId") Long orderId) {
        EvaluationVO vo = evaluationService.getEvaluationByOrder(orderId);
        return Result.success(vo);
    }

    @Operation(summary = "获取用户收到的评价")
    @GetMapping("/user/{userId}")
    public Result<PageResult<EvaluationVO>> getUserEvaluations(
            @PathVariable(name = "userId") Long userId,
            @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<EvaluationVO> page = evaluationService.getUserEvaluations(userId, pageNum, pageSize);
        return Result.success(PageResult.of(page));
    }
}
