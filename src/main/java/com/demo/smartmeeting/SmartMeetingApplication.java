package com.demo.smartmeeting;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.mybatis.spring.annotation.MapperScan;

@SpringBootApplication
@MapperScan("com.demo.smartmeeting.mapper")
public class SmartMeetingApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartMeetingApplication.class, args);
    }

}
