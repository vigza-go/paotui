package com.campus.runner.service.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.runner.service.dto.ReportCreateDTO;
import com.campus.runner.service.entity.ReportAppeal;

public interface ReportService extends IService<ReportAppeal> {

    void createReport(ReportCreateDTO dto, Long userId);
}
