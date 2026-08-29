package org.example.consultantcancer.service;

import org.example.consultantcancer.mapper.UserSessionMapper;
import org.example.consultantcancer.mapper.VerificationCodeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class CleanupService {

    @Autowired
    private VerificationCodeMapper verificationCodeMapper;
    
    @Autowired
    private UserSessionMapper userSessionMapper;

    /**
     * 每小时清理过期的验证码
     */
    @Scheduled(fixedRate = 3600000) // 1小时
    public void cleanupExpiredVerificationCodes() {
        try {
            // 检查表是否存在
            int deletedCount = verificationCodeMapper.deleteExpiredCodes();
            if (deletedCount > 0) {
                System.out.println("清理了 " + deletedCount + " 个过期验证码");
            }
        } catch (Exception e) {
            // 如果是表不存在的错误，忽略
            if (e.getMessage() != null && e.getMessage().contains("doesn't exist")) {
                System.out.println("验证码表尚未创建，跳过清理任务");
            } else {
                System.err.println("清理过期验证码失败: " + e.getMessage());
            }
        }
    }

    /**
     * 每小时清理过期的会话
     */
    @Scheduled(fixedRate = 3600000) // 1小时
    public void cleanupExpiredSessions() {
        try {
            // 检查表是否存在
            int deletedCount = userSessionMapper.deleteExpiredSessions();
            if (deletedCount > 0) {
                System.out.println("清理了 " + deletedCount + " 个过期会话");
            }
        } catch (Exception e) {
            // 如果是表不存在的错误，忽略
            if (e.getMessage() != null && e.getMessage().contains("doesn't exist")) {
                System.out.println("会话表尚未创建，跳过清理任务");
            } else {
                System.err.println("清理过期会话失败: " + e.getMessage());
            }
        }
    }
}
