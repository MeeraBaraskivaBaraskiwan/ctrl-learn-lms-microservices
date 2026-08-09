package com.example.course_content_service.Files;

import org.springframework.web.multipart.MultipartFile;
import org.springframework.hateoas.PagedModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.io.IOException;

public interface FileMetadataService {

    
    PagedModel<EntityModel<FileMetadataDTO>> getAllFiles(Pageable pageable);

    EntityModel<FileMetadataDTO> getFileById(Long id);

    EntityModel<FileMetadataDTO> storeCourseContentFile(Long courseContentId, MultipartFile file) throws IOException;

    ResponseEntity<byte[]> loadCourseContentFile(Long courseContentId, Long fileId) throws IOException;

    ResponseEntity<EntityModel<FileMetadataDTO>> deleteFile(Long fileId);

    PagedModel<EntityModel<FileMetadataDTO>> getFilesByCourseContent(Long courseContentId, Pageable pageable);

}
