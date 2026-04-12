package com.campus.runner.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.runner.common.exception.BusinessException;
import com.campus.runner.service.dto.AddressDTO;
import com.campus.runner.service.entity.UserAddress;
import com.campus.runner.service.mapper.UserAddressMapper;
import com.campus.runner.service.service.UserAddressService;
import com.campus.runner.service.vo.AddressVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserAddressServiceImpl extends ServiceImpl<UserAddressMapper, UserAddress> implements UserAddressService {

    @Override
    public List<AddressVO> getUserAddresses(Long userId) {
        List<UserAddress> addresses = lambdaQuery()
                .eq(UserAddress::getUserId, userId)
                .orderByDesc(UserAddress::getIsDefault)
                .orderByDesc(UserAddress::getCreateTime)
                .list();
        
        return addresses.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public AddressVO getAddressDetail(Long id) {
        UserAddress address = getById(id);
        if (address == null) {
            throw new BusinessException("地址不存在");
        }
        return convertToVO(address);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createAddress(Long userId, AddressDTO dto) {
        UserAddress address = new UserAddress();
        BeanUtil.copyProperties(dto, address);
        address.setUserId(userId);
        
        if (dto.getIsDefault() != null && dto.getIsDefault() == 1) {
            clearDefault(userId);
        }
        
        save(address);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAddress(Long userId, AddressDTO dto) {
        UserAddress address = getById(dto.getId());
        if (address == null) {
            throw new BusinessException("地址不存在");
        }
        
        if (!address.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此地址");
        }
        
        BeanUtil.copyProperties(dto, address);
        
        if (dto.getIsDefault() != null && dto.getIsDefault() == 1) {
            clearDefault(userId);
        }
        
        updateById(address);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAddress(Long userId, Long id) {
        UserAddress address = getById(id);
        if (address == null) {
            throw new BusinessException("地址不存在");
        }
        
        if (!address.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此地址");
        }
        
        removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultAddress(Long userId, Long id) {
        UserAddress address = getById(id);
        if (address == null) {
            throw new BusinessException("地址不存在");
        }
        
        if (!address.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此地址");
        }
        
        clearDefault(userId);
        
        address.setIsDefault(1);
        updateById(address);
    }

    private void clearDefault(Long userId) {
        lambdaUpdate()
                .eq(UserAddress::getUserId, userId)
                .set(UserAddress::getIsDefault, 0)
                .update();
    }

    private AddressVO convertToVO(UserAddress address) {
        AddressVO vo = new AddressVO();
        BeanUtil.copyProperties(address, vo);
        return vo;
    }
}
