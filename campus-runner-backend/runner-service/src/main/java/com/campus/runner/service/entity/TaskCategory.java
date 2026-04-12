package com.campus.runner.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.runner.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("task_category")
public class TaskCategory extends BaseEntity {

    private String name;

    private String icon;

    private String description;

    private Integer sortOrder;

    private Integer status;
}
