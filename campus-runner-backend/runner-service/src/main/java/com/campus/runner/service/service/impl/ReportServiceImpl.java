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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportServiceImpl extends ServiceImpl<ReportAppealMapper, ReportAppeal> implements ReportService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createReport(ReportCreateDTO dto, Long userId) {
        if (userId.equals(dto.getReportedId())) {
            throw new BusinessException("不能举报自己");
        }

        ReportAppeal report = new ReportAppeal();
        BeanUtil.copyProperties(dto, report);
        report.setReportNo(SnowflakeIdGenerator.generateOrderNo(SystemConstant.ORDER_NO_PREFIX));
        report.setReporterId(userId);
        report.setStatus(0); // 待处理

        if (dto.getImages() != null && !dto.getImages().isEmpty()) {
            report.setImages(JSONUtil.toJsonStr(dto.getImages()));
        }

        save(report);
    }
}
