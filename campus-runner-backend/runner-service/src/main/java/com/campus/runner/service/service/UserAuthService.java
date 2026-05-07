package com.campus.runner.service.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.runner.service.dto.UserAuthApplyDTO;
import com.campus.runner.service.entity.UserAuth;
import com.campus.runner.service.vo.UserAuthVO;

/**
 * 用户认证服务
 */
public interface UserAuthService extends IService<UserAuth> {

    /**
     * 申请认证
     */
    void applyAuth(UserAuthApplyDTO applyDTO, Long userId);

    /**
     * 获取用户的认证信息
     */
    UserAuthVO getMyAuthInfo(Long userId);

    /**
     * 审核认证申请
     * @param authId 认证ID
     * @param pass 是否通过
     * @param rejectReason 拒绝原因（如果不通过）
     */
    void auditAuth(Long authId, boolean pass, String rejectReason);
}
