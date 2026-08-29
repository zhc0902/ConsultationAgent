package org.example.consultantcancer.controller;

import org.example.consultantcancer.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * 发送注册验证码
     */
    @PostMapping("/send-register-code")
    public Map<String, Object> sendRegisterCode(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            String phone = request.get("phone");
            if (phone == null || phone.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "手机号不能为空");
                return response;
            }
            
            boolean success = authService.sendVerificationCode(phone, AuthService.CODE_TYPE_REGISTER);
            if (success) {
                response.put("success", true);
                response.put("message", "验证码发送成功");
            } else {
                response.put("success", false);
                response.put("message", "验证码发送失败");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    /**
     * 发送登录验证码
     */
    @PostMapping("/send-login-code")
    public Map<String, Object> sendLoginCode(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            String phone = request.get("phone");
            if (phone == null || phone.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "手机号不能为空");
                return response;
            }
            
            boolean success = authService.sendVerificationCode(phone, AuthService.CODE_TYPE_LOGIN);
            if (success) {
                response.put("success", true);
                response.put("message", "验证码发送成功");
            } else {
                response.put("success", false);
                response.put("message", "验证码发送失败");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            String phone = request.get("phone");
            String code = request.get("code");
            String password = request.get("password");
            String confirmPassword = request.get("confirmPassword");
            
            // 参数验证
            if (phone == null || phone.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "手机号不能为空");
                return response;
            }
            if (code == null || code.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "验证码不能为空");
                return response;
            }
            if (password == null || password.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "密码不能为空");
                return response;
            }
            if (confirmPassword == null || confirmPassword.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "确认密码不能为空");
                return response;
            }
            
            String sessionToken = authService.register(phone, code, password, confirmPassword);
            
            response.put("success", true);
            response.put("message", "注册成功");
            response.put("sessionToken", sessionToken);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            String phone = request.get("phone");
            String password = request.get("password");
            String code = request.get("code");
            
            // 参数验证
            if (phone == null || phone.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "手机号不能为空");
                return response;
            }
            if (password == null || password.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "密码不能为空");
                return response;
            }
            if (code == null || code.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "验证码不能为空");
                return response;
            }
            
            String sessionToken = authService.login(phone, password, code);
            
            response.put("success", true);
            response.put("message", "登录成功");
            response.put("sessionToken", sessionToken);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    /**
     * 验证会话
     */
    @PostMapping("/validate-session")
    public Map<String, Object> validateSession(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            String sessionToken = request.get("sessionToken");
            if (sessionToken == null || sessionToken.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "会话令牌不能为空");
                return response;
            }
            
            var user = authService.validateSession(sessionToken);
            if (user != null) {
                response.put("success", true);
                response.put("message", "会话有效");
                response.put("user", user);
            } else {
                response.put("success", false);
                response.put("message", "会话无效或已过期");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public Map<String, Object> logout(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            String sessionToken = request.get("sessionToken");
            if (sessionToken == null || sessionToken.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "会话令牌不能为空");
                return response;
            }
            
            boolean success = authService.logout(sessionToken);
            if (success) {
                response.put("success", true);
                response.put("message", "登出成功");
            } else {
                response.put("success", false);
                response.put("message", "登出失败");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }
}
