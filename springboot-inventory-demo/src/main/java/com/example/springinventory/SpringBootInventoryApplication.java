package com.example.springinventory;

import com.example.springinventory.service.InventoryService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SpringBootInventoryApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringBootInventoryApplication.class, args);
    }

    @Bean
    ApplicationRunner seedData(InventoryService inventoryService) {
        return new ApplicationRunner() {
            @Override
            public void run(ApplicationArguments args) {
                inventoryService.initSeedData();
            }
        };
    }
}
