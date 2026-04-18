package com.projectman.backend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.projectman.backend")
public class ProjectmanApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProjectmanApplication.class, args);
    }
}
