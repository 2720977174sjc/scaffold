package com.aurora.scaffold;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@SpringBootApplication
@Validated
@MapperScan("com.aurora.scaffold.mapper")
public class SpringBootScaffoldApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringBootScaffoldApplication.class, args);
    }

    @Bean
    public CommandLineRunner commandLineRunner(@Autowired Environment environment) {
        return args -> {
            // 格式化当前时间
            String startTime = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            // 获取应用端口和上下文路径
            String port = environment.getProperty("server.port", "8080");
            String contextPath = environment.getProperty("server.servlet.context-path", "");

            // 构建启动地址
            String baseUrl = "http://localhost:" + port + contextPath;

            // 打印启动成功信息
            System.out.println("\n==============================================");
            System.out.println("=====  Spring Boot Scaffold Application Started  =====");
            System.out.println("=====  Start Time: " + startTime + "  =====");
            System.out.println("=====  Status: Running Successfully  =====");
            System.out.println("=====  Base URL: " + baseUrl + "  =====");
            System.out.println("==============================================\n");
        };
    }


}
