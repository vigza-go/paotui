package com.campus.runner.service.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.runner.service.dto.LoginDTO;
import com.campus.runner.service.dto.RegisterDTO;
import com.campus.runner.service.dto.UserUpdateDTO;
import com.campus.runner.service.entity.User;
import com.campus.runner.service.vo.LoginVO;
import com.campus.runner.service.vo.UserVO;

public interface UserService extends IService<User> {

    LoginVO login(LoginDTO loginDTO);

    LoginVO loginByWechat(String code);

    void register(RegisterDTO registerDTO);

    void sendSmsCode(String phone);

    UserVO getCurrentUser();

    UserVO getUserById(Long userId);

    void updateUser(UserUpdateDTO updateDTO);

    void updatePassword(String oldPassword, String newPassword);

    void updatePhone(String phone, String code);
}
