package com.example.course_service.CourseInstructors;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CourseInstructorDTO {
    private Long id;

    @NotNull(message = "Instructor id must not be null")
    private Long instructorId;

    @NotNull(message = "Course id must not be null")
    private Long courseId;

    @NotBlank(message = "Semester must not be blank")
    private String semester;

    @Min(value = 1, message = "Section number must be at least 1")
    private int sectionNumber;
}
