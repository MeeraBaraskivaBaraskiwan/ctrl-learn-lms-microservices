package com.example.course_content_service.CourseContents;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "course-service")
public interface CourseClient {
   @GetMapping("/courses/{id}")
    CourseDto getCourseById(@PathVariable("id") Long id);
}

