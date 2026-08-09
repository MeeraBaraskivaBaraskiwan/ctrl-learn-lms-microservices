package com.example.course_content_service.Files;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;


import com.example.course_content_service.CourseContents.CourseContent;
import com.example.course_content_service.CourseContents.CourseContentRepository;
import com.example.course_content_service.Exceptions.ResourceNotFoundException;
import com.example.course_content_service.Exceptions.ValidationException;

import jakarta.annotation.PostConstruct;

@Service
public class FileMetadataServiceImpl implements FileMetadataService {

    private static final Logger logger = LoggerFactory.getLogger(FileMetadataServiceImpl.class);

    private final FileMetadataRepository fileMetadataRepository;
    private final FileMetadataAssembler fileMetadataAssembler;
    private final PagedResourcesAssembler<FileMetadataDTO> pagedAssembler;

    private final CourseContentRepository courseContentRepository;


    @Value("${file.upload.course-content-dir}")
    private String courseContentDir;

    @Value("${file.upload.max-size}")
    private long maxFileSize;

    public FileMetadataServiceImpl(
            FileMetadataRepository fileMetadataRepository,
            FileMetadataAssembler fileMetadataAssembler,
            PagedResourcesAssembler<FileMetadataDTO> pagedAssembler,
            CourseContentRepository courseContentRepository
    ) {
        this.fileMetadataRepository = fileMetadataRepository;
        this.fileMetadataAssembler = fileMetadataAssembler;
        this.pagedAssembler = pagedAssembler;
        this.courseContentRepository = courseContentRepository;
    }

    @PostConstruct
    public void init() {
        createDirectory(courseContentDir);
    }

    private void createDirectory(String dirPath) {
    Path path = Paths.get(dirPath);
    try {
        Files.createDirectories(path);
        logger.info("Directory ensured: {}", dirPath);
    } catch (IOException e) {
        logger.error("Failed to create directory: {}", dirPath, e);
        throw new RuntimeException("Could not create directory: " + dirPath, e);
    }
    }
    @Override
    public PagedModel<EntityModel<FileMetadataDTO>> getAllFiles(Pageable pageable) {
        logger.info("Fetching all files with pageable: {}", pageable);
        Page<FileMetadataDTO> page = fileMetadataRepository
                .findAll(pageable)
                .map(FileMetadataMapper::toDTO);
        logger.info("Successfully fetched {} files", page.getTotalElements());
        return pagedAssembler.toModel(page, fileMetadataAssembler);
    }

    @Override
    public EntityModel<FileMetadataDTO> getFileById(Long id) {
        logger.info("Fetching file metadata with ID: {}", id);
        FileMetadata metadata = fileMetadataRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("File metadata not found for ID: {}", id);
                    return new ResourceNotFoundException("File metadata not found for ID: " + id);
                });
        logger.info("Successfully fetched file metadata with ID: {}", id);
        return fileMetadataAssembler.toModel(FileMetadataMapper.toDTO(metadata));
    }

    

    private FileMetadata storeFileInternal(MultipartFile file, CourseContent courseContent) throws IOException {
        logger.info("Storing file: {}", file.getOriginalFilename());
        String originalFilename = file.getOriginalFilename();
        String fileExtension = extractFileExtension(originalFilename);
        String storedFilename = UUID.randomUUID().toString() + fileExtension;
        String directoryPath = courseContentDir;


        Path filePath = Paths.get(directoryPath, storedFilename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        if (file.getSize() > maxFileSize) {
            logger.error("File size exceeds maximum allowed limit ({} bytes): {}", maxFileSize, file.getSize());
            throw new ValidationException("File size exceeds maximum allowed limit (" + maxFileSize + " bytes).");
        }

        FileMetadata fileMetadata = new FileMetadata();
        fileMetadata.setOriginalFilename(originalFilename);
        fileMetadata.setStoredFilename(storedFilename);
        fileMetadata.setFileExtension(fileExtension);
        fileMetadata.setFileSize(file.getSize());
        fileMetadata.setCourseContent(courseContent);


        logger.info("File stored successfully: {}", storedFilename);
        return fileMetadataRepository.save(fileMetadata);
    }

    
    private ResponseEntity<byte[]> loadFileInternal(FileMetadata fileMetadata, String baseDirectory) throws IOException {
        logger.info("Loading file from directory: {} with stored filename: {}", baseDirectory, fileMetadata.getStoredFilename());
        Path filePath = Paths.get(baseDirectory, fileMetadata.getStoredFilename());

        if (!Files.exists(filePath)) {
            logger.error("File not found on disk: {}", fileMetadata.getStoredFilename());
            throw new ResourceNotFoundException("File not found on disk: " + fileMetadata.getStoredFilename());
        }

        byte[] fileData = Files.readAllBytes(filePath);
        String contentType = Files.probeContentType(filePath);

        logger.info("File loaded successfully: {}", fileMetadata.getStoredFilename());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, contentType != null ? contentType : "application/octet-stream")
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileMetadata.getOriginalFilename() + "\"")
                .body(fileData);
    }

    @Override
    public ResponseEntity<EntityModel<FileMetadataDTO>> deleteFile(Long fileId) {
        logger.info("Deleting file with ID: {}", fileId);

        FileMetadata fileMetadata = fileMetadataRepository.findById(fileId)
                .orElseThrow(() -> {
                    logger.error("File metadata not found for ID: {}", fileId);
                    return new ResourceNotFoundException("File metadata not found for ID: " + fileId);
                });

        String directoryPath = courseContentDir;

        Path filePath = Paths.get(directoryPath, fileMetadata.getStoredFilename());
        try {
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                logger.info("File deleted from disk: {}", filePath);
            }
        } catch (IOException e) {
            logger.error("Failed to delete file from disk: {}", filePath, e);
            throw new ValidationException("Failed to delete file from disk: " + filePath);
        }

        fileMetadataRepository.delete(fileMetadata);
        logger.info("File metadata deleted successfully for ID: {}", fileId);
        return ResponseEntity.noContent().build();
    }

    private String extractFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        int lastDot = filename.lastIndexOf(".");
        return filename.substring(lastDot).toLowerCase();
    }

  

    @Override
    public PagedModel<EntityModel<FileMetadataDTO>> getFilesByCourseContent(Long courseContentId, Pageable pageable) {
        logger.info("Fetching files for course content ID: {}", courseContentId);
        Page<FileMetadataDTO> page = fileMetadataRepository
                .findByCourseContent_Id(courseContentId, pageable)
                .map(FileMetadataMapper::toDTO);
        logger.info("Successfully fetched {} files for course content ID: {}", page.getTotalElements(), courseContentId);
        return pagedAssembler.toModel(page, fileMetadataAssembler);
    }

    @Override
    public EntityModel<FileMetadataDTO> storeCourseContentFile(Long courseContentId, MultipartFile file) throws IOException {
        logger.info("Storing course content file for course content ID: {}", courseContentId);
        if (file.isEmpty()) {
            logger.warn("Attempted to store an empty file for course content ID: {}", courseContentId);
            throw new ValidationException("Cannot store an empty file.");
        }

        CourseContent courseContent = courseContentRepository.findById(courseContentId)
                .orElseThrow(() -> {
                    logger.error("CourseContent not found for ID: {}", courseContentId);
                    return new ResourceNotFoundException("CourseContent with ID " + courseContentId + " not found");
                });

        if (file.getSize() > maxFileSize) {
            logger.error("File size exceeds the maximum allowed limit ({} bytes): {}", maxFileSize, file.getSize());
            throw new ValidationException("File size exceeds the maximum allowed limit (" + maxFileSize + " bytes).");
        }

        FileMetadata savedMetadata = storeFileInternal(file, courseContent);
        logger.info("Successfully stored course content file for course content ID: {}", courseContentId);
        return fileMetadataAssembler.toModel(FileMetadataMapper.toDTO(savedMetadata));
    }

    @Override
    public ResponseEntity<byte[]> loadCourseContentFile(Long courseContentId, Long fileId) throws IOException {
        logger.info("Loading course content file with ID: {} for course content ID: {}", fileId, courseContentId);
        FileMetadata fileMetadata = fileMetadataRepository.findById(fileId)
                .orElseThrow(() -> {
                    logger.error("File metadata not found for ID: {}", fileId);
                    return new ResourceNotFoundException("File metadata not found for ID: " + fileId);
                });

        if (fileMetadata.getCourseContent() == null || !fileMetadata.getCourseContent().getId().equals(courseContentId)) {
            logger.error("File does not belong to course content with ID: {}", courseContentId);
            throw new ValidationException("File does not belong to course content with ID " + courseContentId);
        }

        Path filePath = Paths.get(courseContentDir, fileMetadata.getStoredFilename());
        if (!Files.exists(filePath)) {
            logger.error("File not found on disk: {}", fileMetadata.getStoredFilename());
            throw new ResourceNotFoundException("File not found on disk: " + fileMetadata.getStoredFilename());
        }

        byte[] fileData = Files.readAllBytes(filePath);
        String contentType = Files.probeContentType(filePath);

        logger.info("File loaded successfully: {}", fileMetadata.getStoredFilename());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, contentType != null ? contentType : "application/octet-stream")
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileMetadata.getOriginalFilename() + "\"")
                .body(fileData);
    }
}

