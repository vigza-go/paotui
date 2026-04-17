package com.campus.runner.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.runner.common.constant.SystemConstant;
import com.campus.runner.common.enums.OrderStatusEnum;
import com.campus.runner.common.exception.BusinessException;
import com.campus.runner.common.exception.OrderException;
import com.campus.runner.common.utils.SnowflakeIdGenerator;
import com.campus.runner.service.dto.TaskCreateDTO;
import com.campus.runner.service.dto.TaskQueryDTO;
import com.campus.runner.service.entity.TaskCategory;
import com.campus.runner.service.entity.TaskOrder;
import com.campus.runner.service.entity.User;
import com.campus.runner.service.mapper.TaskCategoryMapper;
import com.campus.runner.service.mapper.TaskOrderMapper;
import com.campus.runner.service.mapper.UserMapper;
import com.campus.runner.service.service.TaskOrderService;
import com.campus.runner.service.vo.TaskDetailVO;
import com.campus.runner.service.vo.TaskListVO;
import com.campus.runner.service.vo.UserSimpleVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskOrderServiceImpl extends ServiceImpl<TaskOrderMapper, TaskOrder> implements TaskOrderService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private TaskCategoryMapper categoryMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createTask(TaskCreateDTO createDTO, Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        TaskOrder order = new TaskOrder();
        BeanUtil.copyProperties(createDTO, order);
        order.setOrderNo(SnowflakeIdGenerator.generateOrderNo(SystemConstant.ORDER_NO_PREFIX));
        order.setPublisherId(userId);
        order.setStatus(OrderStatusEnum.PENDING.getCode());
        order.setPlatformFee(createDTO.getReward().multiply(new BigDecimal("0.05")));
        order.setActualAmount(createDTO.getReward().subtract(order.getPlatformFee()));

        save(order);
        return order.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelTask(Long taskId, Long userId, String reason) {
        TaskOrder order = getById(taskId);

        if (order == null) {
            throw OrderException.notFound();
        }

        if (!order.getPublisherId().equals(userId)) {
            throw OrderException.noPermission();
        }

        if (order.getStatus() != OrderStatusEnum.PENDING.getCode()) {
            throw OrderException.cannotCancel();
        }

        order.setStatus(OrderStatusEnum.CANCELLED.getCode());
        order.setCancelReason(reason);
        order.setCancelBy(userId);
        order.setCancelTime(LocalDateTime.now());

        updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void acceptTask(Long taskId, Long userId) {
        TaskOrder order = getById(taskId);

        if (order == null) {
            throw OrderException.notFound();
        }

        if (order.getStatus() != OrderStatusEnum.PENDING.getCode()) {
            throw OrderException.alreadyAccepted();
        }

        if (order.getPublisherId().equals(userId)) {
            throw OrderException.cannotAcceptOwn();
        }

        order.setRunnerId(userId);
        order.setStatus(OrderStatusEnum.ACCEPTED.getCode());

        updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTaskStatus(Long taskId, Integer status) {
        TaskOrder order = getById(taskId);
        if (order == null) {
            throw OrderException.notFound();
        }
        order.setStatus(status);
        updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pickupTask(Long taskId, Long userId, String pickupImage) {
        TaskOrder order = getById(taskId);

        if (order == null) {
            throw OrderException.notFound();
        }

        if (!order.getRunnerId().equals(userId)) {
            throw OrderException.noPermission();
        }

        if (order.getStatus() != OrderStatusEnum.ACCEPTED.getCode()) {
            throw OrderException.statusError();
        }

        order.setStatus(OrderStatusEnum.IN_PROGRESS.getCode());
        order.setPickupTime(LocalDateTime.now());
        if (StrUtil.isNotBlank(pickupImage)) {
            order.setPickupImage(pickupImage);
        }

        updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeTask(Long taskId, Long userId, String deliveryImage) {
        TaskOrder order = getById(taskId);

        if (order == null) {
            throw OrderException.notFound();
        }

        if (!order.getRunnerId().equals(userId)) {
            throw OrderException.noPermission();
        }

        if (order.getStatus() != OrderStatusEnum.IN_PROGRESS.getCode()) {
            throw OrderException.statusError();
        }

        order.setStatus(OrderStatusEnum.WAITING_CONFIRM.getCode());
        order.setDeliveryTime(LocalDateTime.now());
        if (StrUtil.isNotBlank(deliveryImage)) {
            order.setDeliveryImage(deliveryImage);
        }

        updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmTask(Long taskId, Long userId) {
        TaskOrder order = getById(taskId);

        if (order == null) {
            throw OrderException.notFound();
        }

        if (!order.getPublisherId().equals(userId)) {
            throw OrderException.noPermission();
        }

        if (order.getStatus() != OrderStatusEnum.WAITING_CONFIRM.getCode()) {
            throw OrderException.statusError();
        }

        order.setStatus(OrderStatusEnum.COMPLETED.getCode());
        order.setCompleteTime(LocalDateTime.now());

        updateById(order);
    }

    @Override
    public Page<TaskListVO> queryTaskList(TaskQueryDTO queryDTO) {
        Page<TaskOrder> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<TaskOrder> wrapper = new LambdaQueryWrapper<>();

        if (queryDTO.getCategoryId() != null) {
            wrapper.eq(TaskOrder::getCategoryId, queryDTO.getCategoryId());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(TaskOrder::getStatus, queryDTO.getStatus());
        }
        wrapper.eq(TaskOrder::getStatus, OrderStatusEnum.PENDING.getCode());
        wrapper.orderByDesc(TaskOrder::getCreateTime);

        Page<TaskOrder> orderPage = baseMapper.selectPage(page, wrapper);

        Page<TaskListVO> voPage = new Page<>();
        BeanUtil.copyProperties(orderPage, voPage);

        List<TaskListVO> voList = orderPage.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    public TaskDetailVO getTaskDetail(Long taskId) {
        TaskOrder order = getById(taskId);
        if (order == null) {
            throw OrderException.notFound();
        }

        TaskDetailVO vo = new TaskDetailVO();
        BeanUtil.copyProperties(order, vo);

        // 设置分类名称
        if (order.getCategoryId() != null) {
            TaskCategory category = categoryMapper.selectById(order.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getName());
            }
        }

        // 设置状态描述
        vo.setStatusDesc(OrderStatusEnum.getDescByCode(order.getStatus()));

        if (order.getPublisherId() != null) {
            User publisher = userMapper.selectById(order.getPublisherId());
            if (publisher != null) {
                UserSimpleVO publisherVO = new UserSimpleVO();
                publisherVO.setId(publisher.getId());
                publisherVO.setNickname(publisher.getNickname());
                publisherVO.setAvatar(publisher.getAvatar());
                vo.setPublisher(publisherVO);
            }
        }

        if (order.getRunnerId() != null) {
            User runner = userMapper.selectById(order.getRunnerId());
            if (runner != null) {
                UserSimpleVO runnerVO = new UserSimpleVO();
                runnerVO.setId(runner.getId());
                runnerVO.setNickname(runner.getNickname());
                runnerVO.setAvatar(runner.getAvatar());
                vo.setRunner(runnerVO);
            }
        }

        return vo;
    }

    @Override
    public Page<TaskListVO> getMyPublishedTasks(Long userId, Integer status, Integer pageNum, Integer pageSize) {
        Page<TaskOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<TaskOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TaskOrder::getPublisherId, userId);

        if (status != null) {
            wrapper.eq(TaskOrder::getStatus, status);
        }

        wrapper.orderByDesc(TaskOrder::getCreateTime);
        Page<TaskOrder> orderPage = baseMapper.selectPage(page, wrapper);

        Page<TaskListVO> voPage = new Page<>();
        BeanUtil.copyProperties(orderPage, voPage);
        List<TaskListVO> voList = orderPage.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    public Page<TaskListVO> getMyAcceptedTasks(Long userId, Integer status, Integer pageNum, Integer pageSize) {
        Page<TaskOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<TaskOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TaskOrder::getRunnerId, userId);

        if (status != null) {
            wrapper.eq(TaskOrder::getStatus, status);
        }

        wrapper.orderByDesc(TaskOrder::getCreateTime);
        Page<TaskOrder> orderPage = baseMapper.selectPage(page, wrapper);

        Page<TaskListVO> voPage = new Page<>();
        BeanUtil.copyProperties(orderPage, voPage);
        List<TaskListVO> voList = orderPage.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    private TaskListVO convertToVO(TaskOrder order) {
        TaskListVO vo = new TaskListVO();
        BeanUtil.copyProperties(order, vo);

        if (order.getCategoryId() != null) {
            TaskCategory category = categoryMapper.selectById(order.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getName());
            }
        }

        vo.setStatusDesc(OrderStatusEnum.getDescByCode(order.getStatus()));

        return vo;
    }
}