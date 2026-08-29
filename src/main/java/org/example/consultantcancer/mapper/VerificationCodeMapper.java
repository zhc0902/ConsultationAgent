package org.example.consultantcancer.mapper;

import org.apache.ibatis.annotations.*;
import org.example.consultantcancer.pojo.VerificationCode;

@Mapper
public interface VerificationCodeMapper {
    
    @Insert("INSERT INTO verification_codes (phone, code, type, status, expires_at, created_at) " +
            "VALUES (#{phone}, #{code}, #{type}, #{status}, #{expiresAt}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(VerificationCode verificationCode);
    
    @Select("SELECT * FROM verification_codes WHERE phone = #{phone} AND type = #{type} " +
            "AND status = 0 AND expires_at > NOW() ORDER BY created_at DESC LIMIT 1")
    VerificationCode findValidCode(@Param("phone") String phone, @Param("type") Integer type);
    
    @Update("UPDATE verification_codes SET status = 1 WHERE id = #{id}")
    int markAsUsed(Long id);
    
    @Delete("DELETE FROM verification_codes WHERE expires_at < NOW()")
    int deleteExpiredCodes();
}
