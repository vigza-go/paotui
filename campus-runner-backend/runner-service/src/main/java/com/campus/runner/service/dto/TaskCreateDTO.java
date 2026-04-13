package com.campus.runner.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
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
    @Size(min = 5, max = 50, message = "任务标题长度为5-50个字符")
    private String title;

    @Schema(description = "任务描述")
    @Size(max = 500, message = "任务描述不能超过500个字符")
    private String description;

    @Schema(description = "取件联系人")
    @Size(max = 20, message = "取件联系人不能超过20个字符")
    private String pickupName;

    @Schema(description = "取件联系电话")
    @NotBlank(message = "取件联系电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String pickupPhone;

    @Schema(description = "取件地址")
    @NotBlank(message = "取件地址不能为空")
    @Size(min = 5, max = 100, message = "取件地址长度为5-100个字符")
    private String pickupAddress;

    @Schema(description = "取件经度")
    private BigDecimal pickupLongitude;

    @Schema(description = "取件纬度")
    private BigDecimal pickupLatitude;

    @Schema(description = "取件码")
    @Size(max = 20, message = "取件码不能超过20个字符")
    private String pickupCode;

    @Schema(description = "收件人姓名")
    @Size(max = 20, message = "收件人姓名不能超过20个字符")
    private String deliveryName;

    @Schema(description = "收件人电话")
    @NotBlank(message = "收件人电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String deliveryPhone;

    @Schema(description = "送达地址")
    @NotBlank(message = "送达地址不能为空")
    @Size(min = 5, max = 100, message = "送达地址长度为5-100个字符")
    private String deliveryAddress;

    @Schema(description = "送达经度")
    private BigDecimal deliveryLongitude;

    @Schema(description = "送达纬度")
    private BigDecimal deliveryLatitude;

    @Schema(description = "物品名称")
    @Size(max = 50, message = "物品名称不能超过50个字符")
    private String itemName;

    @Schema(description = "物品描述")
    @Size(max = 200, message = "物品描述不能超过200个字符")
    private String itemDescription;

    @Schema(description = "物品重量(kg)")
    @DecimalMax(value = "50.00", message = "物品重量不能超过50kg")
    private BigDecimal itemWeight;

    @Schema(description = "物品图片")
    private String itemImage;

    @Schema(description = "期望送达时间")
    private LocalDateTime expectTime;

    @Schema(description = "赏金金额")
    @NotNull(message = "赏金金额不能为空")
    @DecimalMin(value = "1.00", message = "赏金金额不能低于1元")
    @DecimalMax(value = "9999.99", message = "赏金金额不能超过9999.99元")
    private BigDecimal reward;

    @Schema(description = "备注")
    @Size(max = 200, message = "备注不能超过200个字符")
    private String remark;
}
