package org.example.consultantcancer.pojo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserSession {
    private Long id;
    private Long userId;
    private String sessionToken;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
}
