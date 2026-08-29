package org.example.consultantcancer.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

// 通过以下注解快速构建实体类
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Reservation {
    //定义成员变量
    private Long id;
    private String name;
    private String gender;
    private String phone;
    private LocalDateTime communicationTime;
    private String typeMedical;
    private String detailedSymptoms;
}
