package com.campus.runner.admin.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.runner.common.enums.OrderStatusEnum;
import com.campus.runner.common.result.PageResult;
import com.campus.runner.common.result.Result;
import com.campus.runner.service.entity.TaskCategory;
import com.campus.runner.service.entity.TaskOrder;
import com.campus.runner.service.mapper.TaskCategoryMapper;
import com.campus.runner.service.mapper.TaskOrderMapper;
import com.campus.runner.service.mapper.UserMapper;
import com.campus.runner.service.vo.TaskListVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Tag(name = "订单管理", description = "后台订单管理接口")
@RestController
@RequestMapping("/admin/order")
public class AdminOrderController {

    @Autowired
    private TaskOrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private TaskCategoryMapper categoryMapper;

    @Operation(summary = "订单列表")
    @GetMapping("/list")
    public Result<PageResult<TaskListVO>> list(
            @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "status", required = false) Integer status,
            @RequestParam(name = "categoryId", required = false) Long categoryId) {

        Page<TaskOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<TaskOrder> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(TaskOrder::getOrderNo, keyword)
                    .or().like(TaskOrder::getTitle, keyword));
        }

        if (status != null) {
            wrapper.eq(TaskOrder::getStatus, status);
        }

        if (categoryId != null) {
            wrapper.eq(TaskOrder::getCategoryId, categoryId);
        }

        wrapper.orderByDesc(TaskOrder::getCreateTime);

        Page<TaskOrder> orderPage = orderMapper.selectPage(page, wrapper);

        Page<TaskListVO> resultPage = new Page<>();
        resultPage.setCurrent(orderPage.getCurrent());
        resultPage.setSize(orderPage.getSize());
        resultPage.setTotal(orderPage.getTotal());
        resultPage.setPages(orderPage.getPages());

        List<TaskListVO> voList = orderPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        resultPage.setRecords(voList);

        return Result.success(PageResult.of(resultPage));
    }

    @Operation(summary = "订单详情")
    @GetMapping("/{id}")
    public Result<TaskOrder> detail(@PathVariable(name = "id") Long id) {
        TaskOrder order = orderMapper.selectById(id);
        return Result.success(order);
    }

    @Operation(summary = "任务分类列表")
    @GetMapping("/categories")
    public Result<List<TaskCategory>> categories() {
        List<TaskCategory> categories = categoryMapper.selectList(
                new LambdaQueryWrapper<TaskCategory>().orderByAsc(TaskCategory::getSortOrder)
        );
        return Result.success(categories);
    }

    private TaskListVO convertToVO(TaskOrder order) {
        TaskListVO vo = new TaskListVO();
        BeanUtil.copyProperties(order, vo);
        
        TaskCategory category = categoryMapper.selectById(order.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
        }
        
        OrderStatusEnum statusEnum = OrderStatusEnum.getByCode(order.getStatus());
        if (statusEnum != null) {
            vo.setStatusDesc(statusEnum.getDesc());
        }
        
        return vo;
    }
}
