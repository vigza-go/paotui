package com.campus.runner.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.runner.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("system_notice")
public class SystemNotice extends BaseEntity {

    private String title;

    private String content;

    private Integer type;

    private Integer status;

    private Integer isTop;

    private LocalDateTime publishTime;
}
