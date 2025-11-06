package com.example.webthoitrang;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.data.jdbc.JdbcRepositoriesAutoConfiguration;

@SpringBootApplication(exclude = {JdbcRepositoriesAutoConfiguration.class})
public class WebThoiTrangApplication {

    public static void main(String[] args) {
        SpringApplication.run(WebThoiTrangApplication.class, args);
    }

}
