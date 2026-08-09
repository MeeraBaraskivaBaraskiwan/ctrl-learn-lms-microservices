package com.example.course_content_service.CourseContents;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseContentRepository extends JpaRepository<CourseContent, Long> {
    List<CourseContent> findByCourseId(Long courseId);
    List<CourseContent> findByInstructorId(Long instructorId);
}
