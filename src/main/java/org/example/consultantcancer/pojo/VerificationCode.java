package org.example.consultantcancer.pojo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VerificationCode {
    private Long id;
    private String phone;
    private String code;
    private Integer type; // 1-注册, 2-登录
    private Integer status; // 0-未使用, 1-已使用
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
}
