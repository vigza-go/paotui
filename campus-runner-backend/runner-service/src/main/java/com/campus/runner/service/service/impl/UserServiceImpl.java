package com.campus.runner.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.runner.common.constant.RedisConstant;
import com.campus.runner.common.exception.BusinessException;
import com.campus.runner.common.utils.JwtUtils;
import com.campus.runner.common.utils.PasswordUtils;
import com.campus.runner.common.utils.SmsUtils;
import com.campus.runner.common.utils.UserContextHolder;
import com.campus.runner.common.wechat.WechatService;
import com.campus.runner.service.dto.LoginDTO;
import com.campus.runner.service.dto.RegisterDTO;
import com.campus.runner.service.dto.UserUpdateDTO;
import com.campus.runner.service.entity.User;
import com.campus.runner.service.mapper.UserMapper;
import com.campus.runner.service.service.UserService;
import com.campus.runner.service.vo.LoginVO;
import com.campus.runner.service.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private SmsUtils smsUtils;

    @Autowired
    private WechatService wechatService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        User user = null;
        
        if ("password".equals(loginDTO.getLoginType())) {
            user = lambdaQuery()
                    .eq(User::getPhone, loginDTO.getPhone())
                    .one();
            if (user == null) {
                throw new BusinessException("用户不存在");
            }
            if (!PasswordUtils.matches(loginDTO.getPassword(), user.getPassword())) {
                throw new BusinessException("密码错误");
            }
        } else if ("code".equals(loginDTO.getLoginType())) {
            if (!smsUtils.verifyCode(loginDTO.getPhone(), loginDTO.getCode())) {
                throw new BusinessException("验证码错误");
            }
            user = lambdaQuery()
                    .eq(User::getPhone, loginDTO.getPhone())
                    .one();
            if (user == null) {
                throw new BusinessException("用户不存在，请先注册");
            }
        } else {
            throw new BusinessException("不支持的登录方式");
        }

        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }

        updateLoginInfo(user);

        String token = jwtUtils.generateToken(user.getId(), user.getPhone(), user.getUserType());
        cacheUserToken(user.getId(), token);

        return buildLoginVO(user, token);
    }

    @Override
    public LoginVO loginByWechat(String code) {
        // 使用微信服务通过授权码登录
        WechatService.WechatLoginResult wechatResult = wechatService.loginByCode(code);

        // 查找是否已绑定该微信的用户
        User user = lambdaQuery()
                .eq(User::getWechatOpenid, wechatResult.getOpenid())
                .one();

        // 如果没找到，通过unionid查找（同一开发者账号下）
        if (user == null && wechatResult.getUnionid() != null) {
            user = lambdaQuery()
                    .eq(User::getWechatUnionid, wechatResult.getUnionid())
                    .one();
        }

        // 如果还没找到，自动创建新用户
        if (user == null) {
            user = new User();
            user.setWechatOpenid(wechatResult.getOpenid());
            user.setWechatUnionid(wechatResult.getUnionid());
            user.setNickname(wechatResult.getNickname());
            user.setAvatar(wechatResult.getAvatar());
            user.setPhone(""); // 微信登录用户需要后续绑定手机号
            user.setUserType(1);
            user.setAuthStatus(0);
            user.setCreditScore(100);
            user.setCreditLevel(1);
            user.setStatus(1);
            user.setWechatBindTime(LocalDateTime.now());
            save(user);
        } else {
            // 更新用户信息
            if (wechatResult.getNickname() != null) {
                user.setNickname(wechatResult.getNickname());
            }
            if (wechatResult.getAvatar() != null) {
                user.setAvatar(wechatResult.getAvatar());
            }
            updateById(user);
        }

        // 生成token
        String token = jwtUtils.generateToken(user.getId(), user.getPhone(), user.getUserType());
        cacheUserToken(user.getId(), token);

        return buildLoginVO(user, token);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterDTO registerDTO) {
        if (!smsUtils.verifyCode(registerDTO.getPhone(), registerDTO.getCode())) {
            throw new BusinessException("验证码错误");
        }

        Long count = lambdaQuery()
                .eq(User::getPhone, registerDTO.getPhone())
                .count();
        if (count > 0) {
            throw new BusinessException("手机号已注册");
        }

        count = lambdaQuery()
                .eq(User::getUserNo, registerDTO.getUserNo())
                .count();
        if (count > 0) {
            throw new BusinessException("学号/工号已注册");
        }

        User user = new User();
        user.setPhone(registerDTO.getPhone());
        user.setPassword(PasswordUtils.encode(registerDTO.getPassword()));
        user.setUserNo(registerDTO.getUserNo());
        user.setRealName(registerDTO.getRealName());
        user.setNickname(registerDTO.getRealName());
        user.setUserType(registerDTO.getUserType() != null ? registerDTO.getUserType() : 1);
        user.setAuthStatus(0);
        user.setCreditScore(100);
        user.setCreditLevel(1);
        user.setStatus(1);
        
        save(user);
    }

    @Override
    public void sendSmsCode(String phone) {
        smsUtils.sendCode(phone);
    }

    @Override
    public UserVO getCurrentUser() {
        Long userId = getCurrentUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }
        return getUserById(userId);
    }

    @Override
    public UserVO getUserById(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return BeanUtil.copyProperties(user, UserVO.class);
    }

    @Override
    public void updateUser(UserUpdateDTO updateDTO) {
        Long userId = getCurrentUserId();
        User user = new User();
        user.setId(userId);
        BeanUtil.copyProperties(updateDTO, user);
        updateById(user);
    }

    @Override
    public void updatePassword(String oldPassword, String newPassword) {
        Long userId = getCurrentUserId();
        User user = getById(userId);
        if (!PasswordUtils.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        user.setPassword(PasswordUtils.encode(newPassword));
        updateById(user);
    }

    @Override
    public void updatePhone(String phone, String code) {
        if (!smsUtils.verifyCode(phone, code)) {
            throw new BusinessException("验证码错误");
        }
        
        Long userId = getCurrentUserId();
        Long count = lambdaQuery()
                .eq(User::getPhone, phone)
                .ne(User::getId, userId)
                .count();
        if (count > 0) {
            throw new BusinessException("手机号已被使用");
        }

        User user = new User();
        user.setId(userId);
        user.setPhone(phone);
        updateById(user);
    }

    private Long getCurrentUserId() {
        Long userId = UserContextHolder.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }
        return userId;
    }

    private void updateLoginInfo(User user) {
        User updateUser = new User();
        updateUser.setId(user.getId());
        updateUser.setLastLoginTime(LocalDateTime.now());
        updateById(updateUser);
    }

    private void cacheUserToken(Long userId, String token) {
        String key = RedisConstant.USER_TOKEN + userId;
        redisTemplate.opsForValue().set(key, token, RedisConstant.TOKEN_EXPIRE, TimeUnit.SECONDS);
    }

    private LoginVO buildLoginVO(User user, String token) {
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setUserId(user.getId());
        loginVO.setNickname(user.getNickname());
        loginVO.setAvatar(user.getAvatar());
        loginVO.setPhone(user.getPhone());
        loginVO.setAuthStatus(user.getAuthStatus());
        return loginVO;
    }
}
