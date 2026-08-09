package com.example.course_content_service.CourseContents;

import java.time.LocalDateTime;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CourseContentDTO {
    private Long id;

    @NotNull(message = "Course id must not be null")
    private Long courseId;

    @NotNull(message = "Instructor id must not be null")
    private Long instructorId; 

    @NotBlank(message = "Title must not be blank")
    private String title;
        
    @NotBlank(message = "File type must not be blank")
    private String fileType;
    
    @NotBlank(message = "File URL must not be blank")
    private String fileUrl;
    
    @Min(value = 1, message = "Section number must be at least 1")
    private int sectionNumber;

    private LocalDateTime uploadDate;

}
