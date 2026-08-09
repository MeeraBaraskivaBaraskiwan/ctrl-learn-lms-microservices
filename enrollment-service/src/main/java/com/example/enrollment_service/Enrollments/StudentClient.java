package com.example.enrollment_service.Enrollments;


import com.example.enrollment_service.Enrollments.StudentDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.hateoas.EntityModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service")
public interface StudentClient {
    @GetMapping("/students/{id}")
    EntityModel<StudentDto> getStudent(@PathVariable Long id);
}
