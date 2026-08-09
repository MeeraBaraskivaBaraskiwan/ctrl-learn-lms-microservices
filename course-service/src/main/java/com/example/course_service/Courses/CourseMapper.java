package com.example.course_service.Courses;

import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class CourseMapper {
      private final EnrollmentClient enrollmentClient;

    public CourseMapper(EnrollmentClient enrollmentClient) {
        this.enrollmentClient = enrollmentClient;
    }

    public CourseDTO toDTO(Course course) {
        if (course == null) return null;

        CourseDTO dto = new CourseDTO();
        dto.setId(course.getId());
        dto.setCode(course.getCode());
        dto.setName(course.getName());
        dto.setDescription(course.getDescription());
        dto.setCredits(course.getCredits());

        List<EnrollmentDTO> enrolls = enrollmentClient.getByCourseId(course.getId());
        dto.setEnrollments(enrolls);

        return dto;
    }

    public Course toEntity(CourseDTO dto) {
        if (dto == null) return null;

        return new Course(dto.getName(), dto.getCode(), dto.getDescription(), dto.getCredits());
    }
}
