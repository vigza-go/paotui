package com.campus.runner.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.runner.common.constant.SystemConstant;
import com.campus.runner.common.exception.BusinessException;
import com.campus.runner.common.utils.SnowflakeIdGenerator;
import com.campus.runner.service.dto.ReportCreateDTO;
import com.campus.runner.service.entity.ReportAppeal;
import com.campus.runner.service.mapper.ReportAppealMapper;
import com.campus.runner.service.service.ReportService;
import com.campus.runner.service.service.SensitiveWordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportServiceImpl extends ServiceImpl<ReportAppealMapper, ReportAppeal> implements ReportService {

    @Autowired
    private SensitiveWordService sensitiveWordService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createReport(ReportCreateDTO dto, Long userId) {
        if (userId.equals(dto.getReportedId())) {
            throw new BusinessException("不能举报自己");
        }

        // 敏感词检查
        String fullText = (dto.getReason() != null ? dto.getReason() : "") + " " + (dto.getDescription() != null ? dto.getDescription() : "");
        if (sensitiveWordService.containsSensitiveWord(fullText)) {
            throw new BusinessException("举报内容包含敏感词，请修改后重试");
        }

        ReportAppeal report = new ReportAppeal();
        BeanUtil.copyProperties(dto, report);
        report.setReportNo(SnowflakeIdGenerator.generateOrderNo(SystemConstant.ORDER_NO_PREFIX));
        report.setReporterId(userId);
        report.setStatus(0); // 待处理

        // 空字符串转为 null，避免插入时报错
        if (StrUtil.isBlank(report.getReason())) {
            report.setReason(null);
        }

        if (dto.getImages() != null && !dto.getImages().isEmpty()) {
            report.setImages(JSONUtil.toJsonStr(dto.getImages()));
        }

        save(report);
    }
}
