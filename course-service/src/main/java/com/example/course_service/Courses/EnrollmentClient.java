package com.example.course_service.Courses;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;

@FeignClient(name = "enrollment-service")
public interface EnrollmentClient {
    @GetMapping("/enrollments/by-course")
    List<EnrollmentDTO> getByCourseId(@RequestParam("courseId") Long courseId);
}
