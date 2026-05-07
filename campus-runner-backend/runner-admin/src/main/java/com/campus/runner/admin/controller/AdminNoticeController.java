package com.campus.runner.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.runner.common.result.PageResult;
import com.campus.runner.common.result.Result;
import com.campus.runner.service.entity.SystemNotice;
import com.campus.runner.service.mapper.SystemNoticeMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Tag(name = "公告管理", description = "后台公告管理接口")
@RestController
@RequestMapping("/admin/notice")
public class AdminNoticeController {

    @Autowired
    private SystemNoticeMapper systemNoticeMapper;

    @Operation(summary = "公告列表")
    @GetMapping("/list")
    public Result<PageResult<SystemNotice>> list(
            @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(name = "title", required = false) String title,
            @RequestParam(name = "status", required = false) Integer status) {

        Page<SystemNotice> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SystemNotice> wrapper = new LambdaQueryWrapper<>();

        if (title != null && !title.isEmpty()) {
            wrapper.like(SystemNotice::getTitle, title);
        }

        if (status != null) {
            wrapper.eq(SystemNotice::getStatus, status);
        }

        wrapper.orderByDesc(SystemNotice::getIsTop)
               .orderByDesc(SystemNotice::getCreateTime);

        Page<SystemNotice> noticePage = systemNoticeMapper.selectPage(page, wrapper);
        return Result.success(PageResult.of(noticePage));
    }

    @Operation(summary = "获取公告详情")
    @GetMapping("/{id}")
    public Result<SystemNotice> getDetail(@PathVariable(name = "id") Long id) {
        SystemNotice notice = systemNoticeMapper.selectById(id);
        if (notice == null) {
            return Result.failed("公告不存在");
        }
        return Result.success(notice);
    }

    @Operation(summary = "创建公告")
    @PostMapping("/create")
    public Result<Void> create(@RequestBody SystemNotice notice) {
        notice.setCreateTime(LocalDateTime.now());
        notice.setPublishTime(LocalDateTime.now());
        if (notice.getStatus() == null) {
            notice.setStatus(1);
        }
        if (notice.getIsTop() == null) {
            notice.setIsTop(0);
        }
        systemNoticeMapper.insert(notice);
        return Result.success();
    }

    @Operation(summary = "更新公告")
    @PostMapping("/update")
    public Result<Void> update(@RequestBody SystemNotice notice) {
        notice.setUpdateTime(LocalDateTime.now());
        systemNoticeMapper.updateById(notice);
        return Result.success();
    }

    @Operation(summary = "删除公告")
    @PostMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable(name = "id") Long id) {
        systemNoticeMapper.deleteById(id);
        return Result.success();
    }

    @Operation(summary = "发布/下架公告")
    @PostMapping("/{id}/toggle-status")
    public Result<Void> toggleStatus(@PathVariable(name = "id") Long id) {
        SystemNotice notice = systemNoticeMapper.selectById(id);
        if (notice == null) {
            return Result.failed("公告不存在");
        }
        notice.setStatus(notice.getStatus() == 1 ? 0 : 1);
        notice.setUpdateTime(LocalDateTime.now());
        systemNoticeMapper.updateById(notice);
        return Result.success();
    }

    @Operation(summary = "置顶/取消置顶公告")
    @PostMapping("/{id}/toggle-top")
    public Result<Void> toggleTop(@PathVariable(name = "id") Long id) {
        SystemNotice notice = systemNoticeMapper.selectById(id);
        if (notice == null) {
            return Result.failed("公告不存在");
        }
        notice.setIsTop(notice.getIsTop() == 1 ? 0 : 1);
        notice.setUpdateTime(LocalDateTime.now());
        systemNoticeMapper.updateById(notice);
        return Result.success();
    }
}
