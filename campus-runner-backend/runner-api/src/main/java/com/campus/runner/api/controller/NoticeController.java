package com.campus.runner.api.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.runner.common.result.PageResult;
import com.campus.runner.common.result.Result;
import com.campus.runner.service.service.NoticeService;
import com.campus.runner.service.vo.NoticeVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "公告管理", description = "系统公告相关接口")
@RestController
@RequestMapping("/api/notice")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    @Operation(summary = "获取公告列表")
    @GetMapping("/list")
    public Result<PageResult<NoticeVO>> getNotices(
            @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<NoticeVO> page = noticeService.getPublishedNotices(pageNum, pageSize);
        return Result.success(PageResult.of(page));
    }

    @Operation(summary = "获取公告详情")
    @GetMapping("/{id}")
    public Result<NoticeVO> getNoticeDetail(@PathVariable(name = "id") Long id) {
        NoticeVO vo = noticeService.getNoticeDetail(id);
        return Result.success(vo);
    }
}
