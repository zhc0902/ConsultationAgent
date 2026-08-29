package org.example.consultantcancer.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.example.consultantcancer.pojo.Reservation;
import org.example.consultantcancer.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ReservationTool {
    @Autowired
    private ReservationService reservationService;

    // 工具方法：1.添加预约信息
    @Tool("预约问诊填报服务")
    public void addReservation(@P("问诊者姓名") String name,
                               @P("问诊者性别") String gender,
                               @P("问诊者手机号") String phone,
                               @P("预约沟通时间，格式为：yyyy-mm-dd'T'HH:mm") String communicationTim,
                               @P("问诊类型") String typeMedical,
                               @P("详细症状") String detailedSymptoms)
    {

        Reservation reservation = new Reservation(null,name,gender,phone, LocalDateTime.parse(communicationTim),typeMedical,detailedSymptoms);
        reservationService.insert(reservation);

    }
    // 工具方法：2.查询预约信息
    @Tool("根据问诊者手机号查询预约单")
    public  Reservation findReservationByPhone(@P("问诊者手机号") String phone) {
        return reservationService.findByPhone(phone);
    }
}
