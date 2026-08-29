package org.example.consultantcancer.mapper;

import org.apache.ibatis.annotations.*;
import org.example.consultantcancer.pojo.UserSession;

@Mapper
public interface UserSessionMapper {
    
    @Insert("INSERT INTO user_sessions (user_id, session_token, expires_at, created_at) " +
            "VALUES (#{userId}, #{sessionToken}, #{expiresAt}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserSession userSession);
    
    @Select("SELECT * FROM user_sessions WHERE session_token = #{sessionToken} AND expires_at > NOW()")
    UserSession findValidSession(String sessionToken);
    
    @Delete("DELETE FROM user_sessions WHERE session_token = #{sessionToken}")
    int deleteByToken(String sessionToken);
    
    @Delete("DELETE FROM user_sessions WHERE user_id = #{userId}")
    int deleteByUserId(Long userId);
    
    @Delete("DELETE FROM user_sessions WHERE expires_at < NOW()")
    int deleteExpiredSessions();
}
