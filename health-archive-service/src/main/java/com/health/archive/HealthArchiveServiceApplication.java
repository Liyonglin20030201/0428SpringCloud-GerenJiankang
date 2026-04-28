package com.health.archive;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableFeignClients(basePackages = "com.health.common.feign")
@EnableDiscoveryClient
@MapperScan("com.health.archive.mapper")
@SpringBootApplication
public class HealthArchiveServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(HealthArchiveServiceApplication.class, args);
    }
}
