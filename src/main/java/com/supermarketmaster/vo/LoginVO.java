package com.supermarketmaster.vo;

import lombok.Data;

@Data
public class LoginVO {
    private String token;
    private String username;
    private String realName;
    private String role;
    private String avatar;

    public LoginVO(String token, String username, String realName, String role, String avatar) {
        this.token = token;
        this.username = username;
        this.realName = realName;
        this.role = role;
        this.avatar = avatar;
    }
}