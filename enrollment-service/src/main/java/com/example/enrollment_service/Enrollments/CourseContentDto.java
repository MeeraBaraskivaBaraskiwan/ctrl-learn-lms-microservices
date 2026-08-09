package com.example.enrollment_service.Enrollments;


import lombok.Data;

@Data
public class CourseContentDto {
    private Long id;
    private String title;
    private String contentType;
    private String url;
    private Long courseId;
}
