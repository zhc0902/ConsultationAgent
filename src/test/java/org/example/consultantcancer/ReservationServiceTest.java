package org.example.consultantcancer;

import org.example.consultantcancer.pojo.Reservation;
import org.example.consultantcancer.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;

@SpringBootTest
public class ReservationServiceTest {

    @Autowired
    private ReservationService reservationService;
    //测试添加
    @Test
    void testInsert(){
        Reservation reservation = new Reservation(null, "小张", "男", "13520934643", LocalDateTime.now(), "代诊", "肠胃感觉不适，夜晚经常反酸");
        reservationService.insert(reservation);
    }
    //测试查询
    @Test
    void testFindByPhone(){
        String phone = "13520934643";
        Reservation result = reservationService.findByPhone(phone);
        System.out.println(result);
    }
}
