package com.example.course_content_service.CourseContents;

import org.springframework.stereotype.Component;


@Component
public class CourseContentMapper {

    public CourseContentDTO toDTO(CourseContent courseContent) {
        if (courseContent == null) return null;

        CourseContentDTO dto = new CourseContentDTO();
        dto.setId(courseContent.getId());
        dto.setCourseId(courseContent.getCourseId());
        dto.setInstructorId(courseContent.getInstructorId());
        dto.setTitle(courseContent.getTitle());
        dto.setFileType(courseContent.getFileType());
        dto.setFileUrl(courseContent.getFileUrl());
        dto.setSectionNumber(courseContent.getSectionNumber());
        dto.setUploadDate(courseContent.getUploadDate());

        return dto;
    }

    public CourseContent toEntity(CourseContentDTO dto) {
     if (dto == null) return null;

        return new CourseContent(
            dto.getCourseId(),
            dto.getInstructorId(),
            dto.getTitle(),
            dto.getFileType(),
            dto.getFileUrl(),
            dto.getSectionNumber()
        );
    }
}
