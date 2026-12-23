package com.travelguide.service;

import com.travelguide.common.BusinessException;
import com.travelguide.dto.PasswordRequest;
import com.travelguide.dto.ProfileRequest;
import com.travelguide.entity.User;
import com.travelguide.mapper.UserMapper;
import com.travelguide.security.SecurityUtils;
import com.travelguide.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserVO updateProfile(ProfileRequest request) {
        Long userId = SecurityUtils.requireLogin().getId();
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getAvatar() != null) {
            user.setAvatar(request.getAvatar());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        userMapper.updateById(user);
        return UserVO.from(user);
    }

    public void changePassword(PasswordRequest request) {
        Long userId = SecurityUtils.requireLogin().getId();
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException(400, "原密码错误");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userMapper.updateById(user);
    }
}
