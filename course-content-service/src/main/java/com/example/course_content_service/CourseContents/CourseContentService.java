package com.example.course_content_service.CourseContents;

import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;

public interface CourseContentService {
    CollectionModel<EntityModel<CourseContentDTO>> all(Pageable pageable);
    EntityModel<CourseContentDTO> one(Long id);
    ResponseEntity<?> addCourseContent(CourseContentDTO dto);
    ResponseEntity<?> deleteCourseContent(Long id);
    CollectionModel<EntityModel<CourseContentDTO>> getContentByCourse(Long courseId);
    CollectionModel<EntityModel<CourseContentDTO>> getContentByInstructor(Long instructorId);
}
