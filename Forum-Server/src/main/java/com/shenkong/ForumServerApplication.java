package com.shenkong;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ForumServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(ForumServerApplication.class, args);
        System.out.println("启动成功");
    }

}
