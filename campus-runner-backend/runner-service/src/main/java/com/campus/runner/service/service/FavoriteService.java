package com.campus.runner.service.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.runner.service.entity.TaskFavorite;
import com.campus.runner.service.vo.TaskListVO;

public interface FavoriteService extends IService<TaskFavorite> {

    void addFavorite(Long userId, Long taskId);

    void removeFavorite(Long userId, Long taskId);

    boolean isFavorite(Long userId, Long taskId);

    Page<TaskListVO> getMyFavorites(Long userId, Integer pageNum, Integer pageSize);
}
