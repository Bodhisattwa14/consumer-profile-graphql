package com.example.consumerprofile;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ConsumerProfileApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConsumerProfileApplication.class, args);
    }
}
