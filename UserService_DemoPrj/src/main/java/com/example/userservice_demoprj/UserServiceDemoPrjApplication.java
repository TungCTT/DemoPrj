package com.example.userservice_demoprj;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableFeignClients
@EnableJpaRepositories
public class UserServiceDemoPrjApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserServiceDemoPrjApplication.class, args);
    }

}
