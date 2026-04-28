package com.health.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.health.common.dto.LoginDTO;
import com.health.common.dto.RegisterDTO;
import com.health.common.entity.User;
import com.health.common.vo.LoginUserVO;

public interface UserService extends IService<User> {

    LoginUserVO login(LoginDTO loginDTO);

    boolean register(RegisterDTO registerDTO);

    User getByUsername(String username);

    LoginUserVO getCurrentUserInfo(Long userId);

    boolean updateUser(User user);

    boolean logout(Long userId);
}
