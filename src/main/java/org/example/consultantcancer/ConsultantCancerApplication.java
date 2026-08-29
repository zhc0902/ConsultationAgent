package org.example.consultantcancer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ConsultantCancerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConsultantCancerApplication.class, args);
    }

}
