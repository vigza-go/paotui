package com.campus.runner.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "地址请求")
public class AddressDTO {

    @Schema(description = "地址ID(更新时必填)")
    private Long id;

    @Schema(description = "收件人姓名")
    @NotBlank(message = "收件人姓名不能为空")
    private String name;

    @Schema(description = "联系电话")
    @NotBlank(message = "联系电话不能为空")
    private String phone;

    @Schema(description = "省份")
    private String province;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "区县")
    private String district;

    @Schema(description = "详细地址")
    @NotBlank(message = "详细地址不能为空")
    private String address;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "地址标签")
    private String tag;

    @Schema(description = "是否默认")
    private Integer isDefault;
}
