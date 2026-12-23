package com.travelguide.controller;

import com.travelguide.common.Result;
import com.travelguide.dto.PasswordRequest;
import com.travelguide.dto.ProfileRequest;
import com.travelguide.service.UserService;
import com.travelguide.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PutMapping("/profile")
    public Result<UserVO> updateProfile(@Valid @RequestBody ProfileRequest request) {
        return Result.success(userService.updateProfile(request));
    }

    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody PasswordRequest request) {
        userService.changePassword(request);
        return Result.success();
    }
}
