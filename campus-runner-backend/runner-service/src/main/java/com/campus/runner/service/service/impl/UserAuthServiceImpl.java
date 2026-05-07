package com.campus.runner.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.runner.common.enums.AuthStatusEnum;
import com.campus.runner.common.exception.BusinessException;
import com.campus.runner.common.utils.UserContextHolder;
import com.campus.runner.service.dto.UserAuthApplyDTO;
import com.campus.runner.service.entity.User;
import com.campus.runner.service.entity.UserAuth;
import com.campus.runner.service.mapper.UserAuthMapper;
import com.campus.runner.service.mapper.UserMapper;
import com.campus.runner.service.service.UserAuthService;
import com.campus.runner.service.vo.UserAuthVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户认证服务实现
 */
@Service
public class UserAuthServiceImpl extends ServiceImpl<UserAuthMapper, UserAuth> implements UserAuthService {

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyAuth(UserAuthApplyDTO applyDTO, Long userId) {
        // 检查是否已有认证申请
        UserAuth existingAuth = lambdaQuery()
                .eq(UserAuth::getUserId, userId)
                .one();

        if (existingAuth != null) {
            Integer status = existingAuth.getAuthStatus();
            // 如果已经认证通过，不能再次申请
            if (status != null && status == AuthStatusEnum.AUTHED.getCode()) {
                throw new BusinessException("您已完成认证，无需再次申请");
            }
            // 如果正在认证中，不能再次申请
            if (status != null && status == AuthStatusEnum.AUTHING.getCode()) {
                throw new BusinessException("您的认证申请正在审核中，请耐心等待");
            }
            // 否则更新申请
            existingAuth.setUserNo(applyDTO.getUserNo());
            existingAuth.setRealName(applyDTO.getRealName());
            existingAuth.setIdCard(applyDTO.getIdCard());
            existingAuth.setCollege(applyDTO.getCollege());
            existingAuth.setMajor(applyDTO.getMajor());
            existingAuth.setGrade(applyDTO.getGrade());
            existingAuth.setClassName(applyDTO.getClassName());
            existingAuth.setEduEmail(applyDTO.getEduEmail());
            existingAuth.setIdCardFront(applyDTO.getIdCardFront());
            existingAuth.setIdCardBack(applyDTO.getIdCardBack());
            existingAuth.setStudentCard(applyDTO.getStudentCard());
            existingAuth.setAuthStatus(AuthStatusEnum.AUTHING.getCode());
            existingAuth.setRejectReason(null);
            existingAuth.setAuditorId(null);
            existingAuth.setAuditTime(null);
            updateById(existingAuth);
        } else {
            // 创建新申请
            UserAuth auth = new UserAuth();
            BeanUtil.copyProperties(applyDTO, auth);
            auth.setUserId(userId);
            auth.setAuthStatus(AuthStatusEnum.AUTHING.getCode());
            save(auth);
        }

        // 更新用户认证状态
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setAuthStatus(AuthStatusEnum.AUTHING.getCode());
            userMapper.updateById(user);
        }
    }

    @Override
    public UserAuthVO getMyAuthInfo(Long userId) {
        UserAuth auth = lambdaQuery()
                .eq(UserAuth::getUserId, userId)
                .one();

        if (auth == null) {
            return null;
        }

        return convertToVO(auth);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditAuth(Long authId, boolean pass, String rejectReason) {
        UserAuth auth = getById(authId);
        if (auth == null) {
            throw new BusinessException("认证申请不存在");
        }

        if (auth.getAuthStatus() != AuthStatusEnum.AUTHING.getCode()) {
            throw new BusinessException("该申请已处理，无需重复审核");
        }

        // 获取当前管理员ID（从上下文）
        Long auditorId = null;
        try {
            auditorId = com.campus.runner.common.utils.AdminContextHolder.getAdminId();
        } catch (Exception e) {
            // 如果不是管理员上下文，使用固定值
            auditorId = 1L;
        }

        if (pass) {
            auth.setAuthStatus(AuthStatusEnum.AUTHED.getCode());
            auth.setRejectReason(null);

            // 更新用户认证状态
            User user = userMapper.selectById(auth.getUserId());
            if (user != null) {
                user.setAuthStatus(AuthStatusEnum.AUTHED.getCode());
                userMapper.updateById(user);
            }
        } else {
            if (rejectReason == null || rejectReason.isBlank()) {
                throw new BusinessException("请填写拒绝原因");
            }
            auth.setAuthStatus(AuthStatusEnum.AUTH_FAILED.getCode());
            auth.setRejectReason(rejectReason);

            // 更新用户认证状态
            User user = userMapper.selectById(auth.getUserId());
            if (user != null) {
                user.setAuthStatus(AuthStatusEnum.AUTH_FAILED.getCode());
                userMapper.updateById(user);
            }
        }

        auth.setAuditorId(auditorId);
        auth.setAuditTime(java.time.LocalDateTime.now());
        updateById(auth);
    }

    private UserAuthVO convertToVO(UserAuth auth) {
        UserAuthVO vo = new UserAuthVO();
        BeanUtil.copyProperties(auth, vo);

        // 设置状态描述
        vo.setAuthStatusDesc(AuthStatusEnum.getDescByCode(auth.getAuthStatus()));

        // 如果已审核，获取审核人信息
        if (auth.getAuditorId() != null) {
            User auditor = userMapper.selectById(auth.getAuditorId());
            if (auditor != null) {
                vo.setAuditorName(auditor.getNickname());
            }
        }

        return vo;
    }
}
