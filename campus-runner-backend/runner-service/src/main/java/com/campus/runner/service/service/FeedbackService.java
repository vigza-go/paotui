package com.campus.runner.service.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.runner.service.dto.FeedbackCreateDTO;
import com.campus.runner.service.entity.UserFeedback;

public interface FeedbackService extends IService<UserFeedback> {

    void createFeedback(FeedbackCreateDTO dto, Long userId);
}
