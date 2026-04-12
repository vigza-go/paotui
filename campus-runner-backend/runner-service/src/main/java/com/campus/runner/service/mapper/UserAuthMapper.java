package com.campus.runner.service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.runner.service.entity.UserAuth;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserAuthMapper extends BaseMapper<UserAuth> {
}
