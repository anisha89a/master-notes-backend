package com.noteapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@EntityScan(basePackages = "com.noteapp.entity")
@EnableJpaRepositories(basePackages = "com.noteapp.repository")
public class MasterNotesApplication {

    public static void main(String[] args) {
        SpringApplication.run(MasterNotesApplication.class, args);
    }
}
