package com.example.course_service.Courses;

import lombok.Data;
import java.time.LocalDate;

@Data
public class EnrollmentDTO {
    private Long id;
    private Long courseId;
    private Long studentId;
    private LocalDate enrolledAt;
}

