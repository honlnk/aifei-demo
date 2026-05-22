package com.example.mybatisplusinventory;

import com.example.mybatisplusinventory.service.InventoryService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@MapperScan("com.example.mybatisplusinventory.mapper")
@SpringBootApplication
public class MyBatisPlusInventoryApplication {

    public static void main(String[] args) {
        SpringApplication.run(MyBatisPlusInventoryApplication.class, args);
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
