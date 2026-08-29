package org.example.consultantcancer.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

@Service
public class DatabaseInitService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @PostConstruct
    public void initDatabase() {
        try {
            System.out.println("开始初始化数据库表...");
            
            // 创建用户表
            String createUsersTable = """
                CREATE TABLE IF NOT EXISTS users (
                    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
                    phone VARCHAR(20) NOT NULL UNIQUE COMMENT '手机号',
                    password VARCHAR(255) NOT NULL COMMENT '密码(加密)',
                    nickname VARCHAR(50) DEFAULT NULL COMMENT '昵称',
                    avatar VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
                    status TINYINT DEFAULT 1 COMMENT '状态: 1-正常, 0-禁用',
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                    last_login_at TIMESTAMP NULL COMMENT '最后登录时间',
                    INDEX idx_phone (phone),
                    INDEX idx_status (status)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表'
                """;
            
            jdbcTemplate.execute(createUsersTable);
            System.out.println("✅ 用户表创建成功");
            
            // 创建验证码表
            String createVerificationCodesTable = """
                CREATE TABLE IF NOT EXISTS verification_codes (
                    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
                    phone VARCHAR(20) NOT NULL COMMENT '手机号',
                    code VARCHAR(10) NOT NULL COMMENT '验证码',
                    type TINYINT NOT NULL COMMENT '类型: 1-注册, 2-登录',
                    status TINYINT DEFAULT 0 COMMENT '状态: 0-未使用, 1-已使用',
                    expires_at TIMESTAMP NOT NULL COMMENT '过期时间',
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                    INDEX idx_phone_type (phone, type),
                    INDEX idx_expires_at (expires_at)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='验证码表'
                """;
            
            jdbcTemplate.execute(createVerificationCodesTable);
            System.out.println("✅ 验证码表创建成功");
            
            // 创建用户会话表
            String createUserSessionsTable = """
                CREATE TABLE IF NOT EXISTS user_sessions (
                    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
                    user_id BIGINT NOT NULL COMMENT '用户ID',
                    session_token VARCHAR(255) NOT NULL UNIQUE COMMENT '会话令牌',
                    expires_at TIMESTAMP NOT NULL COMMENT '过期时间',
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                    INDEX idx_user_id (user_id),
                    INDEX idx_session_token (session_token),
                    INDEX idx_expires_at (expires_at),
                    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户会话表'
                """;
            
            jdbcTemplate.execute(createUserSessionsTable);
            System.out.println("✅ 用户会话表创建成功");
            
            System.out.println("🎉 数据库表初始化完成！");
            
        } catch (Exception e) {
            System.err.println("❌ 数据库表初始化失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
