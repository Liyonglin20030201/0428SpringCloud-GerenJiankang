package com.health.medication;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@EnableFeignClients(basePackages = "com.health.common.feign")
@EnableDiscoveryClient
@MapperScan("com.health.medication.mapper")
@SpringBootApplication
public class MedicationReminderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MedicationReminderServiceApplication.class, args);
    }
}
