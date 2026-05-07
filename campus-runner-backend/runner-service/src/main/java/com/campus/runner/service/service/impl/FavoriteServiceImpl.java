package com.campus.runner.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.runner.common.enums.OrderStatusEnum;
import com.campus.runner.common.exception.BusinessException;
import com.campus.runner.service.entity.TaskCategory;
import com.campus.runner.service.entity.TaskFavorite;
import com.campus.runner.service.entity.TaskOrder;
import com.campus.runner.service.mapper.TaskCategoryMapper;
import com.campus.runner.service.mapper.TaskFavoriteMapper;
import com.campus.runner.service.mapper.TaskOrderMapper;
import com.campus.runner.service.service.FavoriteService;
import com.campus.runner.service.vo.TaskListVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class FavoriteServiceImpl extends ServiceImpl<TaskFavoriteMapper, TaskFavorite> implements FavoriteService {

    @Autowired
    private TaskOrderMapper orderMapper;

    @Autowired
    private TaskCategoryMapper categoryMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addFavorite(Long userId, Long taskId) {
        TaskOrder order = orderMapper.selectById(taskId);
        if (order == null) {
            throw new BusinessException("任务不存在");
        }

        Long count = lambdaQuery()
                .eq(TaskFavorite::getUserId, userId)
                .eq(TaskFavorite::getTaskId, taskId)
                .count();
        if (count > 0) {
            throw new BusinessException("已收藏过该任务");
        }

        TaskFavorite favorite = new TaskFavorite();
        favorite.setUserId(userId);
        favorite.setTaskId(taskId);
        save(favorite);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeFavorite(Long userId, Long taskId) {
        lambdaUpdate()
                .eq(TaskFavorite::getUserId, userId)
                .eq(TaskFavorite::getTaskId, taskId)
                .remove();
    }

    @Override
    public boolean isFavorite(Long userId, Long taskId) {
        return lambdaQuery()
                .eq(TaskFavorite::getUserId, userId)
                .eq(TaskFavorite::getTaskId, taskId)
                .count() > 0;
    }

    @Override
    public Page<TaskListVO> getMyFavorites(Long userId, Integer pageNum, Integer pageSize) {
        Page<TaskFavorite> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<TaskFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TaskFavorite::getUserId, userId)
                .orderByDesc(TaskFavorite::getCreateTime);

        Page<TaskFavorite> favoritePage = page(page, wrapper);

        List<Long> taskIds = favoritePage.getRecords().stream()
                .map(TaskFavorite::getTaskId)
                .collect(Collectors.toList());

        Page<TaskListVO> resultPage = new Page<>();
        resultPage.setCurrent(favoritePage.getCurrent());
        resultPage.setSize(favoritePage.getSize());
        resultPage.setTotal(favoritePage.getTotal());
        resultPage.setPages(favoritePage.getPages());

        if (taskIds.isEmpty()) {
            resultPage.setRecords(List.of());
            return resultPage;
        }

        List<TaskOrder> orders = orderMapper.selectBatchIds(taskIds);
        List<TaskListVO> voList = orders.stream().map(order -> {
            TaskListVO vo = new TaskListVO();
            vo.setId(order.getId());
            vo.setTitle(order.getTitle());
            vo.setCategoryName(order.getCategoryId() != null ? getCategoryName(order.getCategoryId()) : null);
            vo.setReward(order.getReward());
            vo.setStatus(order.getStatus());
            vo.setStatusDesc(OrderStatusEnum.getDescByCode(order.getStatus()));
            vo.setCreateTime(order.getCreateTime());
            return vo;
        }).collect(Collectors.toList());

        resultPage.setRecords(voList);
        return resultPage;
    }

    private String getCategoryName(Long categoryId) {
        if (categoryId == null) return null;
        TaskCategory category = categoryMapper.selectById(categoryId);
        return category != null ? category.getName() : null;
    }
}
