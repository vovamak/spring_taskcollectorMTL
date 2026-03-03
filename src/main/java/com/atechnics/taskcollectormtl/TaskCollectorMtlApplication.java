package com.atechnics.taskcollectormtl;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync

public class TaskCollectorMtlApplication {

    public static void main(String[] args) {
        SpringApplication.run(TaskCollectorMtlApplication.class, args);
    }

}
