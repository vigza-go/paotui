package com.campus.runner.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.runner.service.dto.FeedbackCreateDTO;
import com.campus.runner.service.entity.UserFeedback;
import com.campus.runner.service.mapper.UserFeedbackMapper;
import com.campus.runner.service.service.FeedbackService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FeedbackServiceImpl extends ServiceImpl<UserFeedbackMapper, UserFeedback> implements FeedbackService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createFeedback(FeedbackCreateDTO dto, Long userId) {
        UserFeedback feedback = new UserFeedback();
        BeanUtil.copyProperties(dto, feedback);
        feedback.setUserId(userId);
        feedback.setStatus(0); // 待处理

        if (dto.getImages() != null && !dto.getImages().isEmpty()) {
            feedback.setImages(JSONUtil.toJsonStr(dto.getImages()));
        }

        save(feedback);
    }
}
