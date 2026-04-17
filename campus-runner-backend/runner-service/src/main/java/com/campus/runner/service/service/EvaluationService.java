package com.campus.runner.service.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.runner.service.dto.EvaluationDTO;
import com.campus.runner.service.entity.Evaluation;
import com.campus.runner.service.vo.EvaluationVO;

public interface EvaluationService extends IService<Evaluation> {

    void evaluate(EvaluationDTO evaluationDTO, Long userId);

    EvaluationVO getEvaluationByOrder(Long orderId);

    Page<EvaluationVO> getUserEvaluations(Long userId, Integer pageNum, Integer pageSize);
}
