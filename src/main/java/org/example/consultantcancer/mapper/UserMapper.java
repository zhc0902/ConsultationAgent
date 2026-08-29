package org.example.consultantcancer.mapper;

import org.apache.ibatis.annotations.*;
import org.example.consultantcancer.pojo.User;

import java.util.List;

@Mapper
public interface UserMapper {
    
    @Insert("INSERT INTO users (phone, password, nickname, avatar, status, created_at, updated_at) " +
            "VALUES (#{phone}, #{password}, #{nickname}, #{avatar}, #{status}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);
    
    @Select("SELECT * FROM users WHERE phone = #{phone}")
    User findByPhone(String phone);
    
    @Select("SELECT * FROM users WHERE id = #{id}")
    User findById(Long id);
    
    @Update("UPDATE users SET password = #{password}, updated_at = NOW() WHERE id = #{id}")
    int updatePassword(@Param("id") Long id, @Param("password") String password);
    
    @Update("UPDATE users SET last_login_at = NOW(), updated_at = NOW() WHERE id = #{id}")
    int updateLastLoginTime(Long id);
    
    @Select("SELECT * FROM users WHERE phone = #{phone} AND status = 1")
    User findActiveUserByPhone(String phone);
}
