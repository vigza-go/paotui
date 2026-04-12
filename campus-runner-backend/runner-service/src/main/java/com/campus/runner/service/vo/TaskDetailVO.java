package com.campus.runner.service.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "任务详情")
public class TaskDetailVO {

    @Schema(description = "任务ID")
    private Long id;

    @Schema(description = "订单编号")
    private String orderNo;

    @Schema(description = "任务类型")
    private String categoryName;

    @Schema(description = "任务标题")
    private String title;

    @Schema(description = "任务描述")
    private String description;

    @Schema(description = "取件联系人")
    private String pickupName;

    @Schema(description = "取件联系电话")
    private String pickupPhone;

    @Schema(description = "取件地址")
    private String pickupAddress;

    @Schema(description = "取件码")
    private String pickupCode;

    @Schema(description = "收件人姓名")
    private String deliveryName;

    @Schema(description = "收件人电话")
    private String deliveryPhone;

    @Schema(description = "送达地址")
    private String deliveryAddress;

    @Schema(description = "物品名称")
    private String itemName;

    @Schema(description = "物品描述")
    private String itemDescription;

    @Schema(description = "物品图片")
    private String itemImage;

    @Schema(description = "赏金金额")
    private BigDecimal reward;

    @Schema(description = "订单状态")
    private Integer status;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "期望送达时间")
    private LocalDateTime expectTime;

    @Schema(description = "实际取件时间")
    private LocalDateTime pickupTime;

    @Schema(description = "实际送达时间")
    private LocalDateTime deliveryTime;

    @Schema(description = "完成时间")
    private LocalDateTime completeTime;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "发布时间")
    private LocalDateTime createTime;

    @Schema(description = "发布者信息")
    private UserSimpleVO publisher;

    @Schema(description = "接单者信息")
    private UserSimpleVO runner;

    @Schema(description = "取件凭证")
    private String pickupImage;

    @Schema(description = "送达凭证")
    private String deliveryImage;
}
