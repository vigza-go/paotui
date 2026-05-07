package com.campus.runner.service.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.runner.service.dto.EvaluationDTO;
import com.campus.runner.service.dto.EvaluationReplyDTO;
import com.campus.runner.service.entity.Evaluation;
import com.campus.runner.service.vo.EvaluationVO;

import java.util.List;

public interface EvaluationService extends IService<Evaluation> {

    void evaluate(EvaluationDTO evaluationDTO, Long userId);

    void reply(EvaluationReplyDTO replyDTO, Long userId);

    EvaluationVO getEvaluationByOrder(Long orderId);

    List<EvaluationVO> getOrderEvaluations(Long orderId);

    Page<EvaluationVO> getUserEvaluations(Long userId, Integer pageNum, Integer pageSize);
}
