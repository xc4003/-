package com.example;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.example")
@MapperScan("com.example.demo.dao")
public class LingmaDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(LingmaDemoApplication.class, args);
    }

}
