package com.example.course_content_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.example.course_content_service")
@SpringBootApplication
public class CourseContentServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(CourseContentServiceApplication.class, args);
	}

}
