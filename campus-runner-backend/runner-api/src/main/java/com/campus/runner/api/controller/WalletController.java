package com.campus.runner.api.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.runner.common.annotation.RequireLogin;
import com.campus.runner.common.result.PageResult;
import com.campus.runner.common.result.Result;
import com.campus.runner.common.utils.UserContextHolder;
import com.campus.runner.service.dto.WithdrawApplyDTO;
import com.campus.runner.service.service.WalletService;
import com.campus.runner.service.vo.TransactionRecordVO;
import com.campus.runner.service.vo.WalletVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "钱包管理", description = "钱包、交易、提现相关接口")
@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    @Autowired
    private WalletService walletService;

    @RequireLogin
    @Operation(summary = "获取钱包信息")
    @GetMapping
    public Result<WalletVO> getWalletInfo() {
        Long userId = UserContextHolder.getUserId();
        WalletVO walletVO = walletService.getWalletInfo(userId);
        return Result.success(walletVO);
    }

    @RequireLogin
    @Operation(summary = "申请提现")
    @PostMapping("/withdraw")
    public Result<Void> applyWithdraw(@Valid @RequestBody WithdrawApplyDTO applyDTO) {
        Long userId = UserContextHolder.getUserId();
        walletService.applyWithdraw(userId, applyDTO);
        return Result.success();
    }

    @RequireLogin
    @Operation(summary = "交易记录")
    @GetMapping("/transactions")
    public Result<PageResult<TransactionRecordVO>> getTransactionRecords(
            @RequestParam(name = "type", required = false) Integer type,
            @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Long userId = UserContextHolder.getUserId();
        Page<TransactionRecordVO> page = walletService.getTransactionRecords(userId, type, pageNum, pageSize);
        return Result.success(PageResult.of(page));
    }
}
