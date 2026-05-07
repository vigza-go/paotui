package com.campus.runner.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.runner.common.enums.OrderStatusEnum;
import com.campus.runner.common.exception.BusinessException;
import com.campus.runner.common.utils.UserContextHolder;
import com.campus.runner.service.dto.EvaluationDTO;
import com.campus.runner.service.dto.EvaluationReplyDTO;
import com.campus.runner.service.entity.Evaluation;
import com.campus.runner.service.entity.TaskOrder;
import com.campus.runner.service.entity.User;
import com.campus.runner.service.mapper.EvaluationMapper;
import com.campus.runner.service.mapper.TaskOrderMapper;
import com.campus.runner.service.mapper.UserMapper;
import com.campus.runner.service.service.EvaluationService;
import com.campus.runner.service.service.SensitiveWordService;
import com.campus.runner.service.service.NotificationService;
import com.campus.runner.service.vo.EvaluationVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EvaluationServiceImpl extends ServiceImpl<EvaluationMapper, Evaluation> implements EvaluationService {

    @Autowired
    private TaskOrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private SensitiveWordService sensitiveWordService;

    @Autowired
    private NotificationService notificationService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void evaluate(EvaluationDTO evaluationDTO, Long userId) {
        
        TaskOrder order = orderMapper.selectById(evaluationDTO.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        
        if (order.getStatus() != OrderStatusEnum.COMPLETED.getCode()) {
            throw new BusinessException("订单未完成，无法评价");
        }
        
        Long count = lambdaQuery()
                .eq(Evaluation::getOrderId, evaluationDTO.getOrderId())
                .eq(Evaluation::getEvaluatorId, userId)
                .count();
        if (count > 0) {
            throw new BusinessException("已评价过该订单");
        }

        // 敏感词检查
        if (evaluationDTO.getContent() != null && sensitiveWordService.containsSensitiveWord(evaluationDTO.getContent())) {
            throw new BusinessException("评价内容包含敏感词，请修改后重试");
        }

        Evaluation evaluation = new Evaluation();
        BeanUtil.copyProperties(evaluationDTO, evaluation);
        evaluation.setEvaluatorId(userId);
        
        if (CollUtil.isNotEmpty(evaluationDTO.getTags())) {
            evaluation.setTags(JSONUtil.toJsonStr(evaluationDTO.getTags()));
        }
        if (CollUtil.isNotEmpty(evaluationDTO.getImages())) {
            evaluation.setImages(JSONUtil.toJsonStr(evaluationDTO.getImages()));
        }
        
        if (order.getPublisherId().equals(userId)) {
            evaluation.setEvaluatorType(1);
        } else {
            evaluation.setEvaluatorType(2);
        }
        
        save(evaluation);

        updateUserCredit(evaluationDTO.getEvaluatedId(), evaluationDTO.getScore());

        // 通知被评价方：收到新评价
        notificationService.sendNotification(
                evaluationDTO.getEvaluatedId(),
                3,
                "您收到了新评价",
                "用户对您的服务给出了" + evaluationDTO.getScore() + "星评价",
                String.valueOf(evaluationDTO.getOrderId())
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reply(EvaluationReplyDTO replyDTO, Long userId) {
        Evaluation evaluation = getById(replyDTO.getEvaluationId());
        if (evaluation == null) {
            throw new BusinessException("评价不存在");
        }

        // 只有被评价人才能回复
        if (!evaluation.getEvaluatedId().equals(userId)) {
            throw new BusinessException("只有被评价人才能回复");
        }

        // 敏感词检查
        if (sensitiveWordService.containsSensitiveWord(replyDTO.getReplyContent())) {
            throw new BusinessException("回复内容包含敏感词，请修改后重试");
        }

        // 更新回复内容
        Evaluation updateEvaluation = new Evaluation();
        updateEvaluation.setId(replyDTO.getEvaluationId());
        updateEvaluation.setReplyContent(replyDTO.getReplyContent());
        updateEvaluation.setReplyTime(LocalDateTime.now());
        updateById(updateEvaluation);
    }

    @Override
    public EvaluationVO getEvaluationByOrder(Long orderId) {
        Evaluation evaluation = lambdaQuery()
                .eq(Evaluation::getOrderId, orderId)
                .one();

        if (evaluation == null) {
            return null;
        }

        return convertToVO(evaluation);
    }

    @Override
    public List<EvaluationVO> getOrderEvaluations(Long orderId) {
        List<Evaluation> evaluations = lambdaQuery()
                .eq(Evaluation::getOrderId, orderId)
                .list();

        return evaluations.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public Page<EvaluationVO> getUserEvaluations(Long userId, Integer pageNum, Integer pageSize) {
        Page<Evaluation> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<Evaluation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Evaluation::getEvaluatedId, userId)
                .orderByDesc(Evaluation::getCreateTime);
        
        Page<Evaluation> evaluationPage = page(page, wrapper);
        
        Page<EvaluationVO> resultPage = new Page<>();
        resultPage.setCurrent(evaluationPage.getCurrent());
        resultPage.setSize(evaluationPage.getSize());
        resultPage.setTotal(evaluationPage.getTotal());
        resultPage.setPages(evaluationPage.getPages());
        
        List<EvaluationVO> voList = evaluationPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        resultPage.setRecords(voList);
        
        return resultPage;
    }

    private void updateUserCredit(Long userId, Integer score) {
        User user = userMapper.selectById(userId);
        if (user != null) {
            int newScore = user.getCreditScore() + (score - 3) * 5;
            newScore = Math.max(0, Math.min(200, newScore));
            
            int newLevel = 1;
            if (newScore >= 180) newLevel = 5;
            else if (newScore >= 150) newLevel = 4;
            else if (newScore >= 120) newLevel = 3;
            else if (newScore >= 90) newLevel = 2;
            
            User updateUser = new User();
            updateUser.setId(userId);
            updateUser.setCreditScore(newScore);
            updateUser.setCreditLevel(newLevel);
            userMapper.updateById(updateUser);
        }
    }

    private EvaluationVO convertToVO(Evaluation evaluation) {
        EvaluationVO vo = new EvaluationVO();
        BeanUtil.copyProperties(evaluation, vo);
        
        User evaluator = userMapper.selectById(evaluation.getEvaluatorId());
        if (evaluator != null && evaluation.getIsAnonymous() == 0) {
            vo.setEvaluatorNickname(evaluator.getNickname());
            vo.setEvaluatorAvatar(evaluator.getAvatar());
        }
        
        User evaluated = userMapper.selectById(evaluation.getEvaluatedId());
        if (evaluated != null) {
            vo.setEvaluatedNickname(evaluated.getNickname());
        }
        
        if (evaluation.getTags() != null) {
            vo.setTags(JSONUtil.toList(evaluation.getTags(), String.class));
        }
        if (evaluation.getImages() != null) {
            vo.setImages(JSONUtil.toList(evaluation.getImages(), String.class));
        }
        
        return vo;
    }
}
