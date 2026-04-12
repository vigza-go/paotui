package com.campus.runner.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "创建任务请求")
public class TaskCreateDTO {

    @Schema(description = "任务类型ID")
    @NotNull(message = "任务类型不能为空")
    private Long categoryId;

    @Schema(description = "任务标题")
    @NotBlank(message = "任务标题不能为空")
    private String title;

    @Schema(description = "任务描述")
    private String description;

    @Schema(description = "取件联系人")
    private String pickupName;

    @Schema(description = "取件联系电话")
    @NotBlank(message = "取件联系电话不能为空")
    private String pickupPhone;

    @Schema(description = "取件地址")
    @NotBlank(message = "取件地址不能为空")
    private String pickupAddress;

    @Schema(description = "取件经度")
    private BigDecimal pickupLongitude;

    @Schema(description = "取件纬度")
    private BigDecimal pickupLatitude;

    @Schema(description = "取件码")
    private String pickupCode;

    @Schema(description = "收件人姓名")
    private String deliveryName;

    @Schema(description = "收件人电话")
    @NotBlank(message = "收件人电话不能为空")
    private String deliveryPhone;

    @Schema(description = "送达地址")
    @NotBlank(message = "送达地址不能为空")
    private String deliveryAddress;

    @Schema(description = "送达经度")
    private BigDecimal deliveryLongitude;

    @Schema(description = "送达纬度")
    private BigDecimal deliveryLatitude;

    @Schema(description = "物品名称")
    private String itemName;

    @Schema(description = "物品描述")
    private String itemDescription;

    @Schema(description = "物品重量(kg)")
    private BigDecimal itemWeight;

    @Schema(description = "物品图片")
    private String itemImage;

    @Schema(description = "期望送达时间")
    private LocalDateTime expectTime;

    @Schema(description = "赏金金额")
    @NotNull(message = "赏金金额不能为空")
    private BigDecimal reward;

    @Schema(description = "备注")
    private String remark;
}
