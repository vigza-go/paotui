package com.campus.runner.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.runner.common.result.PageResult;
import com.campus.runner.common.result.Result;
import com.campus.runner.service.entity.WithdrawApply;
import com.campus.runner.service.mapper.WithdrawApplyMapper;
import com.campus.runner.service.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Tag(name = "提现管理", description = "后台提现管理接口")
@RestController
@RequestMapping("/admin/withdraw")
public class AdminWithdrawController {

    @Autowired
    private WithdrawApplyMapper withdrawApplyMapper;

    @Autowired
    private WalletService walletService;

    @Operation(summary = "提现列表")
    @GetMapping("/list")
    public Result<PageResult<WithdrawApply>> list(
            @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(name = "status", required = false) Integer status) {

        Page<WithdrawApply> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<WithdrawApply> wrapper = new LambdaQueryWrapper<>();

        if (status != null) {
            wrapper.eq(WithdrawApply::getStatus, status);
        }

        wrapper.orderByDesc(WithdrawApply::getCreateTime);

        Page<WithdrawApply> applyPage = withdrawApplyMapper.selectPage(page, wrapper);
        return Result.success(PageResult.of(applyPage));
    }

    @Operation(summary = "审核通过")
    @PostMapping("/{id}/approve")
    public Result<Void> approve(@PathVariable(name = "id") Long id) {
        WithdrawApply apply = withdrawApplyMapper.selectById(id);
        if (apply == null) {
            return Result.failed("提现申请不存在");
        }

        // 调用钱包服务处理审核通过逻辑：扣除冻结金额
        walletService.processWithdrawApprove(apply.getUserId(), apply.getAmount(), apply.getId());

        apply.setStatus(1);
        apply.setAuditTime(LocalDateTime.now());
        withdrawApplyMapper.updateById(apply);
        return Result.success();
    }

    @Operation(summary = "审核拒绝")
    @PostMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable(name = "id") Long id, @RequestParam(name = "reason") String reason) {
        WithdrawApply apply = withdrawApplyMapper.selectById(id);
        if (apply == null) {
            return Result.failed("提现申请不存在");
        }

        // 调用钱包服务处理审核拒绝逻辑：解冻金额
        walletService.processWithdrawReject(apply.getUserId(), apply.getAmount(), apply.getId());

        apply.setStatus(2);
        apply.setRejectReason(reason);
        apply.setAuditTime(LocalDateTime.now());
        withdrawApplyMapper.updateById(apply);
        return Result.success();
    }

    @Operation(summary = "确认打款")
    @PostMapping("/{id}/transfer")
    public Result<Void> transfer(@PathVariable(name = "id") Long id, @RequestParam(name = "transferNo") String transferNo) {
        WithdrawApply apply = new WithdrawApply();
        apply.setId(id);
        apply.setStatus(3);
        apply.setTransferNo(transferNo);
        apply.setTransferTime(LocalDateTime.now());
        withdrawApplyMapper.updateById(apply);
        return Result.success();
    }
}