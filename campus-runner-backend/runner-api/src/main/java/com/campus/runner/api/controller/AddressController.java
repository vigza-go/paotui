package com.campus.runner.api.controller;

import com.campus.runner.common.annotation.RequireLogin;
import com.campus.runner.common.result.Result;
import com.campus.runner.common.utils.UserContextHolder;
import com.campus.runner.service.dto.AddressDTO;
import com.campus.runner.service.service.UserAddressService;
import com.campus.runner.service.vo.AddressVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "地址管理", description = "用户地址相关接口")
@RestController
@RequestMapping("/api/address")
public class AddressController {

    @Autowired
    private UserAddressService addressService;

    @RequireLogin
    @Operation(summary = "获取用户地址列表")
    @GetMapping
    public Result<List<AddressVO>> list() {
        Long userId = UserContextHolder.getUserId();
        return Result.success(addressService.getUserAddresses(userId));
    }

    @RequireLogin
    @Operation(summary = "获取地址详情")
    @GetMapping("/{id}")
    public Result<AddressVO> detail(@PathVariable(name = "id") Long id) {
        return Result.success(addressService.getAddressDetail(id));
    }

    @RequireLogin
    @Operation(summary = "新增地址")
    @PostMapping
    public Result<Void> create(@Valid @RequestBody AddressDTO dto) {
        Long userId = UserContextHolder.getUserId();
        addressService.createAddress(userId, dto);
        return Result.success();
    }

    @RequireLogin
    @Operation(summary = "更新地址")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody AddressDTO dto) {
        Long userId = UserContextHolder.getUserId();
        addressService.updateAddress(userId, dto);
        return Result.success();
    }

    @RequireLogin
    @Operation(summary = "删除地址")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable(name = "id") Long id) {
        Long userId = UserContextHolder.getUserId();
        addressService.deleteAddress(userId, id);
        return Result.success();
    }

    @RequireLogin
    @Operation(summary = "设为默认地址")
    @PostMapping("/{id}/default")
    public Result<Void> setDefault(@PathVariable(name = "id") Long id) {
        Long userId = UserContextHolder.getUserId();
        addressService.setDefaultAddress(userId, id);
        return Result.success();
    }
}
