package com.example.course_service.CourseInstructors;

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

import com.example.course_service.Courses.Course;
import com.example.course_service.Courses.CourseRepository;
import com.example.course_service.Exceptions.ResourceNotFoundException;

@Service
public class CourseInstructorServiceImpl implements CourseInstructorService {
    private static final Logger logger = LoggerFactory.getLogger(CourseInstructorServiceImpl.class);

    private final CourseInstructorRepository courseInstructorRepository;
    private final CourseRepository courseRepository;
    private final CourseInstructorModelAssembler assembler;
    private final CourseInstructorMapper courseInstructorMapper;

    public CourseInstructorServiceImpl(
            CourseInstructorRepository courseInstructorRepository,
            CourseRepository courseRepository,
            CourseInstructorModelAssembler assembler,
            CourseInstructorMapper courseInstructorMapper) {
        this.courseInstructorRepository = courseInstructorRepository;
        this.courseRepository = courseRepository;
        this.assembler = assembler;
        this.courseInstructorMapper = courseInstructorMapper;
    }

    @Override
    public CollectionModel<EntityModel<CourseInstructorDTO>> all(Pageable pageable) {
        logger.info("Fetching all course instructors with pageable: {}", pageable);
        Page<CourseInstructor> courseInstructorPage = courseInstructorRepository.findAll(pageable);
        List<EntityModel<CourseInstructorDTO>> courseInstructorDTOs = courseInstructorPage.getContent().stream()
                .map(courseInstructorMapper::toDTO)
                .map(assembler::toModel)
                .collect(Collectors.toList());

        return CollectionModel.of(courseInstructorDTOs, 
                linkTo(methodOn(CourseInstructorController.class).all(pageable)).withSelfRel());
    }

    @Override
    public EntityModel<CourseInstructorDTO> one(Long id) {
        logger.info("Fetching course instructor with id: {}", id);
        CourseInstructor courseInstructor = courseInstructorRepository.findById(id)
        .orElseThrow(() -> {
            logger.error("Course Instructor with id {} not found.", id);
            return new ResourceNotFoundException("Course Instructor with ID " + id + " not found.");
        });
        return assembler.toModel(courseInstructorMapper.toDTO(courseInstructor));
    }

 @Override
public ResponseEntity<?> assignInstructorToCourse(CourseInstructorDTO dto) {
    logger.info("Assigning instructor {} to course {} for semester {} section {}",
        dto.getInstructorId(), dto.getCourseId(), dto.getSemester(), dto.getSectionNumber());

    // 1️⃣ Validate that the course exists
    Course course = courseRepository.findById(dto.getCourseId())
        .orElseThrow(() -> {
            logger.error("Course with ID {} not found.", dto.getCourseId());
            return new ResourceNotFoundException(
                "Course with ID " + dto.getCourseId() + " not found."
            );
        });

  // 2️⃣ Prevent duplicate assignments by primitive IDs
boolean alreadyAssigned = courseInstructorRepository
    .existsByInstructorIdAndCourseAndSemesterAndSectionNumber(
        dto.getInstructorId(),
        course,
        dto.getSemester(),
        dto.getSectionNumber()
    );


if (alreadyAssigned) {
    logger.warn("Instructor {} is already assigned to course {} for semester {} section {}",
        dto.getInstructorId(),
        dto.getCourseId(),
        dto.getSemester(),
        dto.getSectionNumber()
    );
    throw new IllegalStateException(
        "Instructor ID " + dto.getInstructorId()
        + " has already been assigned to Course ID " + dto.getCourseId()
        + " for semester " + dto.getSemester()
        + ", section " + dto.getSectionNumber()
    );
}

    // 3️⃣ Create and save the new assignment
    CourseInstructor assignment = new CourseInstructor(
        dto.getInstructorId(),
        course,
        dto.getSemester(),
        dto.getSectionNumber()
    );
    courseInstructorRepository.save(assignment);

    logger.info("Instructor assigned successfully with assignment id: {}",
        assignment.getId());

    // 4️⃣ Return 201 Created with a self link
    return ResponseEntity
        .created(linkTo(methodOn(CourseInstructorController.class)
            .one(assignment.getId()))
            .toUri())
        .body(courseInstructorMapper.toDTO(assignment));
}

    
    @Override
    public ResponseEntity<?> removeInstructorFromCourse(Long id) {
        logger.info("Removing course instructor assignment with id: {}", id);
        if (!courseInstructorRepository.existsById(id)) {
            logger.error("Course Instructor with id {} not found.", id);
            throw new ResourceNotFoundException("Course Instructor with ID " + id + " not found.");
        }
        courseInstructorRepository.deleteById(id);
        logger.info("Course instructor assignment with id {} removed successfully.", id);
        return ResponseEntity.ok().build();
    }

    @Override
    public CollectionModel<EntityModel<CourseInstructorDTO>> getInstructorsByCourse(Long courseId) {
        logger.info("Fetching instructors for course id: {}", courseId);
        List<EntityModel<CourseInstructorDTO>> instructors = courseInstructorRepository.findByCourseId(courseId).stream()
                .map(courseInstructorMapper::toDTO)
                .map(assembler::toModel)
                .collect(Collectors.toList());
        return CollectionModel.of(instructors);
    }

    @Override
    public CollectionModel<EntityModel<CourseInstructorDTO>> getCoursesByInstructor(Long instructorId) {
        logger.info("Fetching courses for instructor id: {}", instructorId);
        List<EntityModel<CourseInstructorDTO>> courses = courseInstructorRepository.findByInstructorId(instructorId).stream()
                .map(courseInstructorMapper::toDTO)
                .map(assembler::toModel)
                .collect(Collectors.toList());
        return CollectionModel.of(courses);
    }
}
