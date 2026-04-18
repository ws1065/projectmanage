package com.projectman.backend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@MapperScan({
    "com.projectman.backend.comment.mapper",
    "com.projectman.backend.task.mapper",
    "com.projectman.backend.user.mapper"
})
public class ProjectmanApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProjectmanApplication.class, args);
    }
}
