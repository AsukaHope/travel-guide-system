package com.travelguide.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProfileRequest {

    @Size(max = 30, message = "昵称不能超过 30 个字符")
    private String nickname;

    private String avatar;

    @Email(message = "邮箱格式不正确")
    private String email;

    @Size(max = 20, message = "手机号格式不正确")
    private String phone;
}
