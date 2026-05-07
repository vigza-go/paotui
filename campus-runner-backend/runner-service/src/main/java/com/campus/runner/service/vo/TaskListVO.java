package com.campus.runner.service.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "任务列表项")
public class TaskListVO {

    @Schema(description = "任务ID")
    private Long id;

    @Schema(description = "订单编号")
    private String orderNo;

    @Schema(description = "任务类型")
    private String categoryName;

    @Schema(description = "任务标题")
    private String title;

    @Schema(description = "取件地址")
    private String pickupAddress;

    @Schema(description = "送达地址")
    private String deliveryAddress;

    @Schema(description = "赏金金额")
    private BigDecimal reward;

    @Schema(description = "距离(米)")
    private BigDecimal distance;

    @Schema(description = "订单状态")
    private Integer status;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "期望送达时间")
    private LocalDateTime expectTime;

    @Schema(description = "发布时间")
    private LocalDateTime createTime;

    @Schema(description = "发布者昵称")
    private String publisherNickname;

    @Schema(description = "发布者头像")
    private String publisherAvatar;
}
