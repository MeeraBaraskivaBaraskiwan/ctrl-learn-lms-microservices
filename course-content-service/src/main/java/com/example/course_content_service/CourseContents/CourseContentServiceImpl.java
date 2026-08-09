package com.example.course_content_service.CourseContents;

import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;


import com.example.course_content_service.Exceptions.ResourceNotFoundException;


@Service
public class CourseContentServiceImpl implements CourseContentService {
    private static final Logger logger = LoggerFactory.getLogger(CourseContentServiceImpl.class);

    private final CourseContentRepository courseContentRepository;
    private final CourseClient courseClient;
    private final InstructorClient instructorClient;
    private final CourseContentModelAssembler assembler;
    private final CourseContentMapper courseContentMapper;

    public CourseContentServiceImpl(
            CourseContentRepository courseContentRepository,
            CourseClient courseClient,
            InstructorClient instructorClient,
            CourseContentModelAssembler assembler,
            CourseContentMapper courseContentMapper) {
        this.courseContentRepository = courseContentRepository;
        this.courseClient            = courseClient;
        this.instructorClient        = instructorClient;
        this.assembler = assembler;
        this.courseContentMapper = courseContentMapper;
    }

    @Override
    public CollectionModel<EntityModel<CourseContentDTO>> all(Pageable pageable) {
        logger.info("Fetching all course contents with pageable: {}", pageable);

        Page<CourseContent> contents = courseContentRepository.findAll(pageable);
        List<EntityModel<CourseContentDTO>> contentDTOs = contents.getContent().stream()
                .map(courseContentMapper::toDTO)
                .map(assembler::toModel)
                .collect(Collectors.toList());

        return CollectionModel.of(contentDTOs, linkTo(methodOn(CourseContentController.class).all(pageable)).withSelfRel());
    }

    @Override
    public EntityModel<CourseContentDTO> one(Long id) {
        logger.info("Fetching course content with id: {}", id);
        CourseContent content = courseContentRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Course content with ID {} not found.", id);
                    return new ResourceNotFoundException("Course content with ID " + id + " not found.");
                });
        return assembler.toModel(courseContentMapper.toDTO(content));
    }

    @Override
    public ResponseEntity<?> addCourseContent(CourseContentDTO dto) {
        logger.info("Adding course content for course id: {} by instructor id: {}", dto.getCourseId(), dto.getInstructorId());
       InstructorDto instructor = instructorClient.getInstructorById(dto.getInstructorId());
        CourseDto     course     = courseClient.getCourseById(dto.getCourseId());

 CourseContent content = new CourseContent(
            dto.getCourseId(),
            dto.getInstructorId(),
            dto.getTitle(),
            dto.getFileType(),
            dto.getFileUrl(),
            dto.getSectionNumber()
        );   
         courseContentRepository.save(content);
        logger.info("Course content added successfully with id: {}", content.getId());
        return ResponseEntity.ok(courseContentMapper.toDTO(content));
    }

    @Override
    public ResponseEntity<?> deleteCourseContent(Long id) {
        logger.info("Deleting course content with id: {}", id);
        if (!courseContentRepository.existsById(id)) {
            logger.error("Course content with ID {} not found.", id);
            throw new ResourceNotFoundException("Course content with ID " + id + " not found.");
        }
        courseContentRepository.deleteById(id);
        logger.info("Course content with id {} deleted successfully.", id);
        return ResponseEntity.ok().build();
    }

    @Override
    public CollectionModel<EntityModel<CourseContentDTO>> getContentByCourse(Long courseId) {
        logger.info("Fetching course contents for course id: {}", courseId);
        List<EntityModel<CourseContentDTO>> contentDTOs = courseContentRepository.findByCourseId(courseId).stream()
                .map(courseContentMapper::toDTO)
                .map(assembler::toModel)
                .collect(Collectors.toList());
        return CollectionModel.of(contentDTOs);
    }

    @Override
    public CollectionModel<EntityModel<CourseContentDTO>> getContentByInstructor(Long instructorId) {
        logger.info("Fetching course contents for instructor id: {}", instructorId);
        List<EntityModel<CourseContentDTO>> contentDTOs = courseContentRepository.findByInstructorId(instructorId).stream()
                .map(courseContentMapper::toDTO)
                .map(assembler::toModel)
                .collect(Collectors.toList());
        return CollectionModel.of(contentDTOs);
    }
}
