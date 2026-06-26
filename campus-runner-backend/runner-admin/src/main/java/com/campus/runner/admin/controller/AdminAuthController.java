package com.campus.runner.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.runner.common.result.Result;
import com.campus.runner.service.entity.UserAuth;
import com.campus.runner.service.mapper.UserAuthMapper;
import com.campus.runner.service.service.UserAuthService;
import com.campus.runner.service.vo.UserAuthVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员 - 用户认证管理
 */
@Tag(name = "后台管理 - 认证审核", description = "用户认证审核管理")
@RestController
@RequestMapping("/admin/auth")
public class AdminAuthController {

    @Autowired
    private UserAuthService userAuthService;

    @Autowired
    private UserAuthMapper userAuthMapper;

    @Operation(summary = "认证申请列表")
    @GetMapping("/list")
    public Result<Page<UserAuthVO>> listAuthApplications(
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {

        Page<UserAuth> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<UserAuth> wrapper = new LambdaQueryWrapper<>();

        if (status != null) {
            wrapper.eq(UserAuth::getAuthStatus, status);
        }

        wrapper.orderByDesc(UserAuth::getCreateTime);

        Page<UserAuth> resultPage = userAuthMapper.selectPage(page, wrapper);

        // 转换为VO
        Page<UserAuthVO> voPage = new Page<>();
        voPage.setCurrent(resultPage.getCurrent());
        voPage.setSize(resultPage.getSize());
        voPage.setTotal(resultPage.getTotal());
        voPage.setPages(resultPage.getPages());

        // 转换记录列表
        if (resultPage.getRecords() != null && !resultPage.getRecords().isEmpty()) {
            List<UserAuthVO> voList = resultPage.getRecords().stream().map(auth -> {
                UserAuthVO vo = new UserAuthVO();
                cn.hutool.core.bean.BeanUtil.copyProperties(auth, vo);
                // 设置状态描述
                for (com.campus.runner.common.enums.AuthStatusEnum statusEnum : com.campus.runner.common.enums.AuthStatusEnum.values()) {
                    if (statusEnum.getCode().equals(auth.getAuthStatus())) {
                        vo.setAuthStatusDesc(statusEnum.getDesc());
                        break;
                    }
                }
                return vo;
            }).collect(java.util.stream.Collectors.toList());
            voPage.setRecords(voList);
        }

        return Result.success(voPage);
    }

    @Operation(summary = "认证申请详情")
    @GetMapping("/{id}")
    public Result<UserAuthVO> getAuthDetail(@PathVariable("id") Long id) {
        UserAuth auth = userAuthMapper.selectById(id);
        if (auth == null) {
            return Result.failed("认证申请不存在");
        }

        UserAuthVO vo = new UserAuthVO();
        cn.hutool.core.bean.BeanUtil.copyProperties(auth, vo);

        // 设置状态描述
        for (com.campus.runner.common.enums.AuthStatusEnum statusEnum : com.campus.runner.common.enums.AuthStatusEnum.values()) {
            if (statusEnum.getCode().equals(auth.getAuthStatus())) {
                vo.setAuthStatusDesc(statusEnum.getDesc());
                break;
            }
        }

        return Result.success(vo);
    }

    @Operation(summary = "审核认证申请")
    @PostMapping("/audit/{id}")
    public Result<Void> auditAuth(
            @PathVariable("id") Long id,
            @RequestParam("pass") boolean pass,
            @RequestParam(value = "rejectReason", required = false) String rejectReason) {

        userAuthService.auditAuth(id, pass, rejectReason);
        return Result.success();
    }

    @Operation(summary = "待审核数量")
    @GetMapping("/pending-count")
    public Result<Long> getPendingCount() {
        Long count = userAuthMapper.selectCount(
                new LambdaQueryWrapper<UserAuth>()
                        .eq(UserAuth::getAuthStatus, 1) // 认证中
        );
        return Result.success(count);
    }
}
