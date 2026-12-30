package com.api.aluguelsocial;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@ConfigurationPropertiesScan
@SpringBootApplication
public class AluguelSocialApplication {

    public static void main(String[] args) {
        SpringApplication.run(AluguelSocialApplication.class, args);
    }

}