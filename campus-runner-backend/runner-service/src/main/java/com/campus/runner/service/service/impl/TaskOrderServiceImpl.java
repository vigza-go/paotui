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
import com.campus.runner.common.utils.UserContextHolder;
import com.campus.runner.service.dto.TaskCreateDTO;
import com.campus.runner.service.dto.TaskQueryDTO;
import com.campus.runner.service.entity.TaskCategory;
import com.campus.runner.service.entity.TaskOrder;
import com.campus.runner.service.entity.User;
import com.campus.runner.service.mapper.TaskCategoryMapper;
import com.campus.runner.service.mapper.TaskOrderMapper;
import com.campus.runner.service.mapper.UserMapper;
import com.campus.runner.service.service.TaskOrderService;
import com.campus.runner.service.service.WalletService;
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

    @Autowired
    private WalletService walletService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createTask(TaskCreateDTO createDTO) {
        Long userId = getCurrentUserId();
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
    public void cancelTask(Long taskId, String reason) {
        Long userId = getCurrentUserId();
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
    public void acceptTask(Long taskId) {
        Long userId = getCurrentUserId();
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
    public void pickupTask(Long taskId, String pickupImage) {
        Long userId = getCurrentUserId();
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
    public void completeTask(Long taskId, String deliveryImage) {
        Long userId = getCurrentUserId();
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
    public void confirmTask(Long taskId) {
        Long userId = getCurrentUserId();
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
        
        walletService.income(order.getRunnerId(), order.getActualAmount(), order.getId(), "任务完成收入");
        
        updateById(order);
    }

    @Override
    public Page<TaskListVO> queryTaskList(TaskQueryDTO queryDTO) {
        Page<TaskOrder> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        LambdaQueryWrapper<TaskOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TaskOrder::getStatus, OrderStatusEnum.PENDING.getCode());
        
        if (queryDTO.getCategoryId() != null) {
            wrapper.eq(TaskOrder::getCategoryId, queryDTO.getCategoryId());
        }
        
        if (StrUtil.isNotBlank(queryDTO.getKeyword())) {
            wrapper.and(w -> w.like(TaskOrder::getTitle, queryDTO.getKeyword())
                    .or().like(TaskOrder::getDescription, queryDTO.getKeyword()));
        }
        
        if (queryDTO.getMinReward() != null) {
            wrapper.ge(TaskOrder::getReward, queryDTO.getMinReward());
        }
        
        if (queryDTO.getMaxReward() != null) {
            wrapper.le(TaskOrder::getReward, queryDTO.getMaxReward());
        }
        
        wrapper.orderByDesc(TaskOrder::getCreateTime);
        
        Page<TaskOrder> orderPage = page(page, wrapper);
        
        Page<TaskListVO> resultPage = new Page<>();
        resultPage.setCurrent(orderPage.getCurrent());
        resultPage.setSize(orderPage.getSize());
        resultPage.setTotal(orderPage.getTotal());
        resultPage.setPages(orderPage.getPages());
        
        List<TaskListVO> voList = orderPage.getRecords().stream()
                .map(this::convertToListVO)
                .collect(Collectors.toList());
        resultPage.setRecords(voList);
        
        return resultPage;
    }

    @Override
    public TaskDetailVO getTaskDetail(Long taskId) {
        TaskOrder order = getById(taskId);
        if (order == null) {
            throw OrderException.notFound();
        }
        
        TaskDetailVO vo = new TaskDetailVO();
        BeanUtil.copyProperties(order, vo);
        
        TaskCategory category = categoryMapper.selectById(order.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
        }
        
        vo.setStatusDesc(OrderStatusEnum.getByCode(order.getStatus()).getDesc());
        
        User publisher = userMapper.selectById(order.getPublisherId());
        if (publisher != null) {
            UserSimpleVO publisherVO = new UserSimpleVO();
            publisherVO.setId(publisher.getId());
            publisherVO.setNickname(publisher.getNickname());
            publisherVO.setAvatar(publisher.getAvatar());
            publisherVO.setCreditLevel(publisher.getCreditLevel());
            vo.setPublisher(publisherVO);
        }
        
        if (order.getRunnerId() != null) {
            User runner = userMapper.selectById(order.getRunnerId());
            if (runner != null) {
                UserSimpleVO runnerVO = new UserSimpleVO();
                runnerVO.setId(runner.getId());
                runnerVO.setNickname(runner.getNickname());
                runnerVO.setAvatar(runner.getAvatar());
                runnerVO.setCreditLevel(runner.getCreditLevel());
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
        
        Page<TaskOrder> orderPage = page(page, wrapper);
        
        Page<TaskListVO> resultPage = new Page<>();
        resultPage.setCurrent(orderPage.getCurrent());
        resultPage.setSize(orderPage.getSize());
        resultPage.setTotal(orderPage.getTotal());
        resultPage.setPages(orderPage.getPages());
        
        List<TaskListVO> voList = orderPage.getRecords().stream()
                .map(this::convertToListVO)
                .collect(Collectors.toList());
        resultPage.setRecords(voList);
        
        return resultPage;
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
        
        Page<TaskOrder> orderPage = page(page, wrapper);
        
        Page<TaskListVO> resultPage = new Page<>();
        resultPage.setCurrent(orderPage.getCurrent());
        resultPage.setSize(orderPage.getSize());
        resultPage.setTotal(orderPage.getTotal());
        resultPage.setPages(orderPage.getPages());
        
        List<TaskListVO> voList = orderPage.getRecords().stream()
                .map(this::convertToListVO)
                .collect(Collectors.toList());
        resultPage.setRecords(voList);
        
        return resultPage;
    }

    private Long getCurrentUserId() {
        Long userId = UserContextHolder.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "用户未登录");
        }
        return userId;
    }

    private TaskListVO convertToListVO(TaskOrder order) {
        TaskListVO vo = new TaskListVO();
        BeanUtil.copyProperties(order, vo);
        
        TaskCategory category = categoryMapper.selectById(order.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
        }
        
        vo.setStatusDesc(OrderStatusEnum.getByCode(order.getStatus()).getDesc());
        
        User publisher = userMapper.selectById(order.getPublisherId());
        if (publisher != null) {
            vo.setPublisherNickname(publisher.getNickname());
            vo.setPublisherAvatar(publisher.getAvatar());
        }
        
        return vo;
    }
}
