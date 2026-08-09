package com.example.course_content_service.CourseContents;



import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.example.course_content_service.Files.FileMetadata;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "course_contents", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"course_id", "instructor_id", "title", "sectionNumber"})
})
public class CourseContent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

     @Column(name = "course_id", nullable = false)
    private Long courseId; 

    @Column(name = "instructor_id", nullable = false)
    private Long instructorId; 

    @OneToMany(mappedBy = "courseContent", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FileMetadata> fileMetadataList = new ArrayList<>();


    @Column(nullable = false)
    private String title; 
    
    @Column(nullable = false)
    private String fileType; 
    
    @Column(nullable = false)
    private String fileUrl; 
    
    @Column(nullable = false)
    private int sectionNumber;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime uploadDate = LocalDateTime.now(); 

    public CourseContent(Long courseId, Long instructorId, String title, String fileType, String fileUrl, int sectionNumber) {
        this.courseId = courseId;
        this.instructorId = instructorId;
        this.title = title;
        this.fileType = fileType;
        this.fileUrl = fileUrl;
        this.sectionNumber = sectionNumber;
        this.uploadDate = LocalDateTime.now();
    }
}
