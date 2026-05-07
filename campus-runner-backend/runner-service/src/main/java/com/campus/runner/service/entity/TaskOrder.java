package com.campus.runner.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.runner.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("task_order")
public class TaskOrder extends BaseEntity {

    private String orderNo;

    private Long categoryId;

    private Long publisherId;

    private Long runnerId;

    private String title;

    private String description;

    private String pickupName;

    private String pickupPhone;

    private String pickupAddress;

    private BigDecimal pickupLongitude;

    private BigDecimal pickupLatitude;

    private String pickupCode;

    private String deliveryName;

    private String deliveryPhone;

    private String deliveryAddress;

    private BigDecimal deliveryLongitude;

    private BigDecimal deliveryLatitude;

    private String itemName;

    private String itemDescription;

    private BigDecimal itemWeight;

    private String itemImage;

    private LocalDateTime expectTime;

    private LocalDateTime pickupTime;

    private LocalDateTime deliveryTime;

    private LocalDateTime completeTime;

    private LocalDateTime cancelTime;

    private BigDecimal reward;

    private BigDecimal platformFee;

    private BigDecimal actualAmount;

    private Integer status;

    private String cancelReason;

    private Long cancelBy;

    private String pickupImage;

    private String deliveryImage;

    private String remark;

    private BigDecimal distance;
}
