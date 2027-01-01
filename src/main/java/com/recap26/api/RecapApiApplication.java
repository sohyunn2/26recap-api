package com.recap26.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class RecapApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(RecapApiApplication.class, args);
    }

}
