package com.campus.runner.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "地址请求")
public class AddressDTO {

    @Schema(description = "地址ID(更新时必填)")
    private Long id;

    @Schema(description = "收件人姓名")
    @NotBlank(message = "收件人姓名不能为空")
    @Size(min = 2, max = 20, message = "收件人姓名长度为2-20个字符")
    private String name;

    @Schema(description = "联系电话")
    @NotBlank(message = "联系电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Schema(description = "省份")
    @Size(max = 20, message = "省份不能超过20个字符")
    private String province;

    @Schema(description = "城市")
    @Size(max = 20, message = "城市不能超过20个字符")
    private String city;

    @Schema(description = "区县")
    @Size(max = 20, message = "区县不能超过20个字符")
    private String district;

    @Schema(description = "详细地址")
    @NotBlank(message = "详细地址不能为空")
    @Size(min = 5, max = 100, message = "详细地址长度为5-100个字符")
    private String address;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "地址标签")
    @Size(max = 10, message = "地址标签不能超过10个字符")
    private String tag;

    @Schema(description = "是否默认: 0-否 1-是")
    private Integer isDefault;
}
