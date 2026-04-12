package com.campus.runner.service.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.runner.service.dto.AddressDTO;
import com.campus.runner.service.entity.UserAddress;
import com.campus.runner.service.vo.AddressVO;

import java.util.List;

public interface UserAddressService extends IService<UserAddress> {

    List<AddressVO> getUserAddresses(Long userId);

    AddressVO getAddressDetail(Long id);

    void createAddress(Long userId, AddressDTO dto);

    void updateAddress(Long userId, AddressDTO dto);

    void deleteAddress(Long userId, Long id);

    void setDefaultAddress(Long userId, Long id);
}
