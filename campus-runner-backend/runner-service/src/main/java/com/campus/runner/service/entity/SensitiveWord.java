package com.campus.runner.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.runner.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sensitive_word")
public class SensitiveWord extends BaseEntity {

    private String word;

    private Integer type;

    private String replacement;

    private Integer status;
}
