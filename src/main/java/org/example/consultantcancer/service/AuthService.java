package org.example.consultantcancer.service;

import org.example.consultantcancer.mapper.UserMapper;
import org.example.consultantcancer.mapper.UserSessionMapper;
import org.example.consultantcancer.mapper.VerificationCodeMapper;
import org.example.consultantcancer.pojo.User;
import org.example.consultantcancer.pojo.UserSession;
import org.example.consultantcancer.pojo.VerificationCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class AuthService {

    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private VerificationCodeMapper verificationCodeMapper;
    
    @Autowired
    private UserSessionMapper userSessionMapper;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // 验证码类型常量
    public static final int CODE_TYPE_REGISTER = 1;
    public static final int CODE_TYPE_LOGIN = 2;
    
    // 验证码有效期（分钟）
    private static final int CODE_EXPIRE_MINUTES = 5;
    
    // 会话有效期（天）
    private static final int SESSION_EXPIRE_DAYS = 7;

    /**
     * 发送验证码
     */
    public boolean sendVerificationCode(String phone, int type) {
        try {
            // 检查手机号格式
            if (!isValidPhone(phone)) {
                throw new IllegalArgumentException("手机号格式不正确");
            }
            
            // 检查是否频繁发送
            String rateLimitKey = "sms_rate_limit:" + phone;
            if (redisTemplate.hasKey(rateLimitKey)) {
                throw new IllegalArgumentException("验证码发送过于频繁，请稍后再试");
            }
            
            // 生成6位数字验证码
            String code = generateVerificationCode();
            
            // 保存验证码到数据库
            VerificationCode verificationCode = new VerificationCode();
            verificationCode.setPhone(phone);
            verificationCode.setCode(code);
            verificationCode.setType(type);
            verificationCode.setStatus(0);
            verificationCode.setExpiresAt(LocalDateTime.now().plusMinutes(CODE_EXPIRE_MINUTES));
            
            verificationCodeMapper.insert(verificationCode);
            
            // 设置发送频率限制（60秒内只能发送一次）
            redisTemplate.opsForValue().set(rateLimitKey, "1", 60, TimeUnit.SECONDS);
            
            // 这里应该调用短信服务发送验证码，暂时打印到控制台
            System.out.println("发送验证码到 " + phone + ": " + code);
            
            return true;
        } catch (Exception e) {
            System.err.println("发送验证码失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 验证验证码
     */
    public boolean verifyCode(String phone, String code, int type) {
        try {
            VerificationCode verificationCode = verificationCodeMapper.findValidCode(phone, type);
            if (verificationCode == null) {
                return false;
            }
            
            if (!verificationCode.getCode().equals(code)) {
                return false;
            }
            
            // 标记验证码为已使用
            verificationCodeMapper.markAsUsed(verificationCode.getId());
            return true;
        } catch (Exception e) {
            System.err.println("验证验证码失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 用户注册
     */
    public String register(String phone, String code, String password, String confirmPassword) {
        try {
            // 验证密码
            if (!password.equals(confirmPassword)) {
                throw new IllegalArgumentException("两次输入的密码不一致");
            }
            
            if (password.length() < 6) {
                throw new IllegalArgumentException("密码长度不能少于6位");
            }
            
            // 验证验证码
            if (!verifyCode(phone, code, CODE_TYPE_REGISTER)) {
                throw new IllegalArgumentException("验证码错误或已过期");
            }
            
            // 检查手机号是否已注册
            User existingUser = userMapper.findByPhone(phone);
            if (existingUser != null) {
                throw new IllegalArgumentException("该手机号已注册");
            }
            
            // 创建新用户
            User user = new User();
            user.setPhone(phone);
            user.setPassword(encryptPassword(password));
            user.setNickname("用户" + phone.substring(7)); // 使用手机号后4位作为默认昵称
            user.setStatus(1);
            
            userMapper.insert(user);
            
            // 创建会话
            return createSession(user.getId());
            
        } catch (Exception e) {
            System.err.println("用户注册失败: " + e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }

    /**
     * 用户登录
     */
    public String login(String phone, String password, String code) {
        try {
            // 验证验证码
            if (!verifyCode(phone, code, CODE_TYPE_LOGIN)) {
                throw new IllegalArgumentException("验证码错误或已过期");
            }
            
            // 查找用户
            User user = userMapper.findActiveUserByPhone(phone);
            if (user == null) {
                throw new IllegalArgumentException("用户不存在或已被禁用");
            }
            
            // 验证密码
            if (!user.getPassword().equals(encryptPassword(password))) {
                throw new IllegalArgumentException("密码错误");
            }
            
            // 更新最后登录时间
            userMapper.updateLastLoginTime(user.getId());
            
            // 创建会话
            return createSession(user.getId());
            
        } catch (Exception e) {
            System.err.println("用户登录失败: " + e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }

    /**
     * 验证会话
     */
    public User validateSession(String sessionToken) {
        try {
            UserSession session = userSessionMapper.findValidSession(sessionToken);
            if (session == null) {
                return null;
            }
            
            return userMapper.findById(session.getUserId());
        } catch (Exception e) {
            System.err.println("验证会话失败: " + e.getMessage());
            return null;
        }
    }

    /**
     * 用户登出
     */
    public boolean logout(String sessionToken) {
        try {
            return userSessionMapper.deleteByToken(sessionToken) > 0;
        } catch (Exception e) {
            System.err.println("用户登出失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 创建会话
     */
    private String createSession(Long userId) {
        String sessionToken = UUID.randomUUID().toString().replace("-", "");
        LocalDateTime expiresAt = LocalDateTime.now().plusDays(SESSION_EXPIRE_DAYS);
        
        UserSession session = new UserSession();
        session.setUserId(userId);
        session.setSessionToken(sessionToken);
        session.setExpiresAt(expiresAt);
        
        userSessionMapper.insert(session);
        
        return sessionToken;
    }

    /**
     * 生成验证码
     */
    private String generateVerificationCode() {
        Random random = new Random();
        return String.format("%06d", random.nextInt(1000000));
    }

    /**
     * 验证手机号格式
     */
    private boolean isValidPhone(String phone) {
        return phone != null && phone.matches("^1[3-9]\\d{9}$");
    }

    /**
     * 加密密码
     */
    private String encryptPassword(String password) {
        return DigestUtils.md5DigestAsHex((password + "consultant_cancer_salt").getBytes());
    }
}
