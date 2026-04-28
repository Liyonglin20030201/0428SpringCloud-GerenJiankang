package com.health.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.health.auth.mapper.RoleMapper;
import com.health.auth.mapper.UserMapper;
import com.health.common.constant.CommonConstants;
import com.health.common.dto.LoginDTO;
import com.health.common.dto.RegisterDTO;
import com.health.common.entity.Role;
import com.health.common.entity.User;
import com.health.common.util.JwtUtil;
import com.health.common.vo.LoginUserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public LoginUserVO login(LoginDTO loginDTO) {
        User user = getByUsername(loginDTO.getUsername());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        if (user.getStatus() != CommonConstants.STATUS_ENABLED) {
            throw new RuntimeException("用户已被禁用");
        }

        Role role = roleMapper.selectById(user.getRoleId());
        String roleCode = role != null ? role.getCode() : CommonConstants.ROLE_USER;

        String token = JwtUtil.generateToken(user.getId(), user.getUsername(), roleCode);

        LoginUserVO vo = new LoginUserVO();
        BeanUtils.copyProperties(user, vo);
        vo.setRoleCode(roleCode);
        vo.setToken(token);
        vo.setExpireTime(LocalDateTime.now().plusDays(1));

        log.info("用户登录成功: {}", user.getUsername());
        return vo;
    }

    @Override
    public boolean register(RegisterDTO registerDTO) {
        if (!StringUtils.hasText(registerDTO.getUsername())) {
            throw new RuntimeException("用户名不能为空");
        }
        if (!StringUtils.hasText(registerDTO.getPassword())) {
            throw new RuntimeException("密码不能为空");
        }

        User existUser = getByUsername(registerDTO.getUsername());
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }

        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setNickname(registerDTO.getNickname() != null ? registerDTO.getNickname() : registerDTO.getUsername());
        user.setPhone(registerDTO.getPhone());
        user.setEmail(registerDTO.getEmail());
        user.setStatus(CommonConstants.STATUS_ENABLED);
        user.setRoleId(3L);
        user.setDeleted(CommonConstants.NOT_DELETED);

        boolean result = save(user);
        if (result) {
            log.info("用户注册成功: {}", user.getUsername());
        }
        return result;
    }

    @Override
    public User getByUsername(String username) {
        return userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username)
                        .eq(User::getDeleted, CommonConstants.NOT_DELETED)
        );
    }

    @Override
    public LoginUserVO getCurrentUserInfo(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        Role role = roleMapper.selectById(user.getRoleId());
        String roleCode = role != null ? role.getCode() : CommonConstants.ROLE_USER;

        LoginUserVO vo = new LoginUserVO();
        BeanUtils.copyProperties(user, vo);
        vo.setRoleCode(roleCode);
        return vo;
    }

    @Override
    public boolean updateUser(User user) {
        User existUser = getById(user.getId());
        if (existUser == null) {
            throw new RuntimeException("用户不存在");
        }
        return updateById(user);
    }

    @Override
    public boolean logout(Long userId) {
        log.info("用户登出: userId={}", userId);
        return true;
    }
}
