package com.example.course_content_service.CourseContents;

import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@Tag(name = "Course Content Management", description = "Operations related to course content management")
@RestController
@RequestMapping("/course-contents")
public class CourseContentController {
    private static final Logger logger = LoggerFactory.getLogger(CourseContentController.class);

    private final CourseContentService courseContentService;

    public CourseContentController(CourseContentService courseContentService) {
        this.courseContentService = courseContentService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR', 'STUDENT')")
    @Operation(summary = "Retrieve all course contents", description = "Returns a paginated list of all course contents.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved course contents")
    })
    @GetMapping
    public CollectionModel<EntityModel<CourseContentDTO>> all(Pageable pageable) {
        logger.info("Fetching all course contents with pageable: {}", pageable);
        return courseContentService.all(pageable);
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR', 'STUDENT')")
    @Operation(summary = "Retrieve a course content by ID", description = "Fetches course content details using the content ID.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved course content"),
        @ApiResponse(responseCode = "404", description = "Course content not found")
    })
    @GetMapping("/{id}")
    public EntityModel<CourseContentDTO> one(@PathVariable Long id) {
        logger.info("Fetching course content with id: {}", id);
        return courseContentService.one(id);
    }


    @PreAuthorize("hasRole('ADMIN', 'INSTRUCTOR')")
    @Operation(summary = "Add course content", description = "Adds new course content.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Course content added successfully"),
        @ApiResponse(responseCode = "400", description = "Bad Request - Invalid input")
    })
    @PostMapping
    public ResponseEntity<?> addCourseContent(@Valid @RequestBody CourseContentDTO dto) {
        logger.info("Adding new course content: {}", dto);
        return courseContentService.addCourseContent(dto);
    }

    
    @PreAuthorize("hasRole('ADMIN', 'INSTRUCTOR')")
    @Operation(summary = "Delete course content", description = "Deletes course content by ID.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Course content deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Course content not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCourseContent(@PathVariable Long id) {
        logger.info("Deleting course content with id: {}", id);
        return courseContentService.deleteCourseContent(id);
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR', 'STUDENT')")
    @Operation(summary = "Get course contents by course", description = "Retrieves a list of course contents for a specific course.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved course contents")
    })
    @GetMapping("/course/{courseId}")
    public CollectionModel<EntityModel<CourseContentDTO>> getContentByCourse(@PathVariable Long courseId) {
        logger.info("Fetching course contents for course id: {}", courseId);
        return courseContentService.getContentByCourse(courseId);
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR', 'STUDENT')")
    @Operation(summary = "Get course contents by instructor", description = "Retrieves a list of course contents by a specific instructor.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved course contents")
    })
    @GetMapping("/instructor/{instructorId}")
    public CollectionModel<EntityModel<CourseContentDTO>> getContentByInstructor(@PathVariable Long instructorId) {
        logger.info("Fetching course contents for instructor id: {}", instructorId);
        return courseContentService.getContentByInstructor(instructorId);
    }
}
