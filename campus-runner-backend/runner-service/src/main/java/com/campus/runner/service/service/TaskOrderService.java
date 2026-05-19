package com.campus.runner.service.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.runner.service.dto.TaskCreateDTO;
import com.campus.runner.service.dto.TaskQueryDTO;
import com.campus.runner.service.entity.TaskOrder;
import com.campus.runner.service.vo.TaskDetailVO;
import com.campus.runner.service.vo.TaskListVO;

public interface TaskOrderService extends IService<TaskOrder> {

    Long createTask(TaskCreateDTO createDTO, Long userId);

    void cancelTask(Long taskId, Long userId, String reason);

    void cancelAccept(Long taskId, Long userId);

    void acceptTask(Long taskId, Long userId);

    void updateTaskStatus(Long taskId, Integer status);

    void pickupTask(Long taskId, Long userId, String pickupImage);

    void completeTask(Long taskId, Long userId, String deliveryImage);

    void confirmTask(Long taskId, Long userId);

    Page<TaskListVO> queryTaskList(TaskQueryDTO queryDTO);

    TaskDetailVO getTaskDetail(Long taskId);

    Page<TaskListVO> getMyPublishedTasks(Long userId, Integer status, Integer pageNum, Integer pageSize);

    Page<TaskListVO> getMyAcceptedTasks(Long userId, Integer status, Integer pageNum, Integer pageSize);

    /**
     * 发起订单申诉
     * @param taskId 任务ID
     * @param userId 用户ID（可以是发布者或接单者）
     * @param reason 申诉原因
     * @param description 申诉描述
     */
    void createAppeal(Long taskId, Long userId, String reason, String description);
}