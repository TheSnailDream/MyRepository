package com.supermarketmaster.vo;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserVO {
    private Integer id;
    private String username;
    private String realName;
    private String role;
    private String roleName;  // 角色名称
    private String phone;
    private String email;
    private Integer status;
    private String statusDesc;  // 状态描述
    private LocalDateTime createTime;
}
