package com.example.enrollment_service.Enrollments;



import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.hateoas.EntityModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "course-content-service")
public interface CourseContentClient {

    @GetMapping("/course-contents/{id}")
    EntityModel<CourseContentDto> getCourseContent(@PathVariable("id") Long id);
}
