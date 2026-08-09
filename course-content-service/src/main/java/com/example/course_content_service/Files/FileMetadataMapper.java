package com.example.course_content_service.Files;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;


import com.example.course_content_service.CourseContents.CourseContent;

@Component
public class FileMetadataMapper {

    private static final Logger logger = LoggerFactory.getLogger(FileMetadataMapper.class);

    public static FileMetadataDTO toDTO(FileMetadata m) {
        FileMetadataDTO dto = new FileMetadataDTO();
        dto.setId(m.getId());
        dto.setOriginalFilename(m.getOriginalFilename());
        dto.setStoredFilename(m.getStoredFilename());
        dto.setFileExtension(m.getFileExtension());
        dto.setFileSize(m.getFileSize());
        dto.setCourseContentId(m.getCourseContent().getId());
        return dto;
    }

    public static FileMetadata toEntity(FileMetadataDTO dto, CourseContent cc) {
        FileMetadata m = new FileMetadata();
        m.setOriginalFilename(dto.getOriginalFilename());
        m.setStoredFilename(dto.getStoredFilename());
        m.setFileExtension(dto.getFileExtension());
        m.setFileSize(dto.getFileSize());
        m.setCourseContent(cc);
        return m;
    }
}

