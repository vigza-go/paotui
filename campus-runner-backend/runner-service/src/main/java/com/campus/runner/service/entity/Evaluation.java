package com.campus.runner.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.runner.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("evaluation")
public class Evaluation extends BaseEntity {

    private Long orderId;

    private Long evaluatorId;

    private Long evaluatedId;

    private Integer evaluatorType;

    private Integer score;

    private Integer speedScore;

    private Integer attitudeScore;

    private Integer qualityScore;

    private String tags;

    private String content;

    private String images;

    private Integer isAnonymous;

    private String replyContent;

    private java.time.LocalDateTime replyTime;
}
