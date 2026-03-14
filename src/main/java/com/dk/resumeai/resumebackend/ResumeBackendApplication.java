package com.dk.resumeai.resumebackend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class ResumeBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(ResumeBackendApplication.class, args);
    }

}
