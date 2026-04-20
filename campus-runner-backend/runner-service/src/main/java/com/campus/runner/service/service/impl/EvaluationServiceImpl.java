package com.campus.runner.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.runner.common.exception.BusinessException;
import com.campus.runner.common.utils.UserContextHolder;
import com.campus.runner.service.dto.EvaluationDTO;
import com.campus.runner.service.entity.Evaluation;
import com.campus.runner.service.entity.TaskOrder;
import com.campus.runner.service.entity.User;
import com.campus.runner.service.mapper.EvaluationMapper;
import com.campus.runner.service.mapper.TaskOrderMapper;
import com.campus.runner.service.mapper.UserMapper;
import com.campus.runner.service.service.EvaluationService;
import com.campus.runner.service.vo.EvaluationVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EvaluationServiceImpl extends ServiceImpl<EvaluationMapper, Evaluation> implements EvaluationService {

    @Autowired
    private TaskOrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void evaluate(EvaluationDTO evaluationDTO, Long userId) {
        
        TaskOrder order = orderMapper.selectById(evaluationDTO.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        
        if (order.getStatus() != 4) {
            throw new BusinessException("订单未完成，无法评价");
        }
        
        Long count = lambdaQuery()
                .eq(Evaluation::getOrderId, evaluationDTO.getOrderId())
                .eq(Evaluation::getEvaluatorId, userId)
                .count();
        if (count > 0) {
            throw new BusinessException("已评价过该订单");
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
