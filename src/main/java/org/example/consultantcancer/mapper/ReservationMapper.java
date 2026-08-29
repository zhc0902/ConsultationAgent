package org.example.consultantcancer.mapper;


import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.example.consultantcancer.pojo.Reservation;

@Mapper
public interface ReservationMapper {

    //1.添加预约信息
    @Insert("insert into reservation_medical(name,gender,phone,communication_time,type_medical,detailed_symptoms) values(#{name},#{gender},#{phone},#{communicationTime},#{typeMedical},#{detailedSymptoms})")
    void insert(Reservation reservation);
    //2.根据手机号查询预约信息
    @Select("select * from reservation_medical where phone=#{phone}")
    Reservation findByPhone(String phone);

}
