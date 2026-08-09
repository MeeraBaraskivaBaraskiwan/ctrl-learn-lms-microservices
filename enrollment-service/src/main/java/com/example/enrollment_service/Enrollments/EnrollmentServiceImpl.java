package com.example.enrollment_service.Enrollments;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.example.enrollment_service.Enrollments.CourseContentDto;

import com.example.enrollment_service.Exceptions.AlreadyExistsException;
import com.example.enrollment_service.Exceptions.ResourceNotFoundException;
import com.example.enrollment_service.Progress.Progress;
import com.example.enrollment_service.Progress.ProgressDTO;
import com.example.enrollment_service.Progress.ProgressRepository;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class EnrollmentServiceImpl implements EnrollmentService {

    private static final Logger logger = LoggerFactory.getLogger(EnrollmentServiceImpl.class);

    private final EnrollmentRepository enrollmentRepository;
    private final ProgressRepository progressRepository;
    private final EnrollmentModelAssembler assembler;
    private final EnrollmentMapper enrollmentMapper;
    private final StudentClient studentClient;
    private final CourseClient courseClient;
    private final CourseContentClient courseContentClient;

    public EnrollmentServiceImpl(
            EnrollmentRepository enrollmentRepository,
            ProgressRepository progressRepository,
            EnrollmentModelAssembler assembler,
            EnrollmentMapper enrollmentMapper,
            StudentClient studentClient,
            CourseClient courseClient,
            CourseContentClient courseContentClient) {
        this.enrollmentRepository = enrollmentRepository;
        this.progressRepository = progressRepository;
        this.assembler = assembler;
        this.enrollmentMapper = enrollmentMapper;
        this.studentClient = studentClient;
        this.courseClient = courseClient;
        this.courseContentClient = courseContentClient;
    }

    @Override
    public CollectionModel<EntityModel<EnrollmentDTO>> all(Pageable pageable) {
        Page<Enrollment> enrollments = enrollmentRepository.findAll(pageable);
        List<EntityModel<EnrollmentDTO>> enrollmentDTOs = enrollments.getContent().stream()
                .map(enrollmentMapper::toDTO)
                .map(assembler::toModel)
                .collect(Collectors.toList());
        return CollectionModel.of(enrollmentDTOs, linkTo(methodOn(EnrollmentController.class).all(pageable)).withSelfRel());
    }

    @Override
    public EntityModel<EnrollmentDTO> one(Long id) {
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment with ID " + id + " not found."));
        return assembler.toModel(enrollmentMapper.toDTO(enrollment));
    }

    @Override
    public ResponseEntity<?> enrollStudent(EnrollmentDTO dto) {
        StudentDto student = studentClient.getStudent(dto.getStudentId()).getContent();
        if (student == null) {
            throw new ResourceNotFoundException("Student with ID " + dto.getStudentId() + " not found.");
        }

        CourseDto course = courseClient.getCourse(dto.getCourseId()).getContent();
        if (course == null) {
            throw new ResourceNotFoundException("Course with ID " + dto.getCourseId() + " not found.");
        }

        if (enrollmentRepository.findByStudentIdAndCourseIdAndSemesterAndSectionNumber(
                dto.getStudentId(), dto.getCourseId(), dto.getSemester(), dto.getSectionNumber()).isPresent()) {
            throw new AlreadyExistsException("Student is already enrolled in this course section for the semester.");
        }

        Enrollment enrollment = new Enrollment(dto.getStudentId(), dto.getCourseId(), dto.getSemester(), dto.getSectionNumber());
        enrollmentRepository.save(enrollment);

        return ResponseEntity.created(linkTo(methodOn(EnrollmentController.class).one(enrollment.getId())).toUri())
                .body(enrollmentMapper.toDTO(enrollment));
    }

    @Override
    public ResponseEntity<?> updateEnrollmentProgress(Long enrollmentId, Long courseContentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment with ID " + enrollmentId + " not found."));

        boolean alreadyCompleted = enrollment.getProgressRecords().stream()
                .anyMatch(p -> p.getCourseContentId() != null && p.getCourseContentId().equals(courseContentId));

        if (alreadyCompleted) {
            return ResponseEntity.badRequest().body("This module has already been completed.");
        }

        EntityModel<CourseContentDto> model = courseContentClient.getCourseContent(courseContentId);
            CourseContentDto contentDto = model.getContent();

            if (contentDto == null) {
                    throw new ResourceNotFoundException("CourseContent with ID " + courseContentId + " not found.");
}


        // Create new progress
        Progress progress = new Progress();
        progress.setEnrollment(enrollment);
        progress.setProgress(0);
        progress.setCompletedTasks(0);
        progress.setTotalTasks(1);
        progress.setUpdatedAt(LocalDateTime.now());
        progress.setCourseContentId(courseContentId);

        progressRepository.save(progress);
        enrollment.getProgressRecords().add(progress);

        // Recalculate progress percentage
        long totalModules = enrollment.getProgressRecords().stream()
                .map(Progress::getCourseContentId)
                .filter(id -> id != null)
                .distinct()
                .count();

        long completedModules = totalModules; // Assume all are completed
        double newProgress = ((double) completedModules / totalModules) * 100;
        enrollment.setCurrentProgress(Math.min(newProgress, 100));

        enrollmentRepository.save(enrollment);

        return ResponseEntity.ok(enrollmentMapper.toDTO(enrollment));
    }

    @Override
    public ResponseEntity<?> removeEnrollment(Long id) {
        if (!enrollmentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Enrollment with ID " + id + " not found.");
        }
        enrollmentRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @Override
    public CollectionModel<EntityModel<EnrollmentDTO>> getEnrollmentsByStudent(Long studentId) {
        List<EntityModel<EnrollmentDTO>> enrollments = enrollmentRepository.findAllByStudentId(studentId).stream()
                .map(enrollmentMapper::toDTO)
                .map(assembler::toModel)
                .collect(Collectors.toList());
        return CollectionModel.of(enrollments);
    }

    @Override
    public CollectionModel<EntityModel<EnrollmentDTO>> getEnrollmentsByCourse(Long courseId) {
        List<EntityModel<EnrollmentDTO>> enrollments = enrollmentRepository.findAllByCourseId(courseId).stream()
                .map(enrollmentMapper::toDTO)
                .map(assembler::toModel)
                .collect(Collectors.toList());
        return CollectionModel.of(enrollments);
    }
}
