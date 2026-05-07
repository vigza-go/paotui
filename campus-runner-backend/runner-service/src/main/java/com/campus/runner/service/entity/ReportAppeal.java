package com.campus.runner.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.runner.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("report_appeal")
public class ReportAppeal extends BaseEntity {

    private String reportNo;

    private Integer type;

    private Long orderId;

    private Long reporterId;

    private Long reportedId;

    private String reason;

    private String description;

    private String images;

    private Integer status;

    private Long handlerId;

    private String handleResult;

    private java.time.LocalDateTime handleTime;
}
