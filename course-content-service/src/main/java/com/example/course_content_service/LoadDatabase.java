package com.example.course_content_service;

import com.example.course_content_service.CourseContents.CourseContent;
import com.example.course_content_service.CourseContents.CourseContentRepository;
import com.example.course_content_service.Files.FileMetadata;
import com.example.course_content_service.Files.FileMetadataRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;

@Component
public class LoadDatabase {

    private static final Logger log = LoggerFactory.getLogger(LoadDatabase.class);

    private final CourseContentRepository contentRepo;
    private final FileMetadataRepository fileRepo;

    public LoadDatabase(CourseContentRepository contentRepo, FileMetadataRepository fileRepo) {
        this.contentRepo = contentRepo;
        this.fileRepo = fileRepo;
    }

    @PostConstruct
    public void initDatabase() {
        log.info("Seeding initial CourseContent and FileMetadata...");

        CourseContent content1 = new CourseContent(1L, 101L, "Intro to Java", "pdf", "https://example.com/java.pdf", 1);
        CourseContent content2 = new CourseContent(1L, 101L, "Java OOP", "ppt", "https://example.com/oop.ppt", 2);
        CourseContent content3 = new CourseContent(2L, 102L, "Data Structures", "pdf", "https://example.com/data.pdf", 1);
        CourseContent content4 = new CourseContent(3L, 103L, "Spring Boot Basics", "video", "https://example.com/spring.mp4", 1);
        CourseContent content5 = new CourseContent(3L, 103L, "REST APIs", "pdf", "https://example.com/rest.pdf", 2);

        content1.setUploadDate(LocalDateTime.now().minusDays(5));
        content2.setUploadDate(LocalDateTime.now().minusDays(3));
        content3.setUploadDate(LocalDateTime.now().minusDays(2));
        content4.setUploadDate(LocalDateTime.now().minusDays(1));
        content5.setUploadDate(LocalDateTime.now());

        contentRepo.saveAll(Arrays.asList(content1, content2, content3, content4, content5));

        // Optional: link some dummy files
        FileMetadata file1 = new FileMetadata(null, "java.pdf", "java-uuid.pdf", ".pdf", 123456L, content1);
        FileMetadata file2 = new FileMetadata(null, "oop.ppt", "oop-uuid.ppt", ".ppt", 345678L, content2);
        FileMetadata file3 = new FileMetadata(null, "spring.mp4", "spring-uuid.mp4", ".mp4", 987654L, content4);

        fileRepo.saveAll(Arrays.asList(file1, file2, file3));

        log.info("Initial CourseContent and FileMetadata inserted.");
    }
}
