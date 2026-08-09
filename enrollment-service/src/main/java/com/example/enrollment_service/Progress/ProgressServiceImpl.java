package com.example.enrollment_service.Progress;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.enrollment_service.Enrollments.CourseContentClient;
import com.example.enrollment_service.Enrollments.CourseContentDto;
import com.example.enrollment_service.Enrollments.Enrollment;
import com.example.enrollment_service.Enrollments.EnrollmentMapper;
import com.example.enrollment_service.Enrollments.EnrollmentRepository;
import com.example.enrollment_service.Exceptions.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;




@Service
public class ProgressServiceImpl implements ProgressService {

    private static final Logger logger = LoggerFactory.getLogger(ProgressServiceImpl.class);

    private final ProgressRepository progressRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ProgressModelAssembler assembler;
    private final ProgressMapper progressMapper;
    private final EnrollmentMapper enrollmentMapper;
    private final CourseContentClient courseContentClient;

    public ProgressServiceImpl(
        ProgressRepository progressRepository,
        EnrollmentRepository enrollmentRepository,
        ProgressModelAssembler assembler,
        ProgressMapper progressMapper,
        EnrollmentMapper enrollmentMapper,
        CourseContentClient courseContentClient
    ) {
        this.progressRepository = progressRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.assembler = assembler;
        this.progressMapper = progressMapper;
        this.enrollmentMapper = enrollmentMapper;
        this.courseContentClient = courseContentClient;
    }

    @Override
    public CollectionModel<EntityModel<ProgressDTO>> getProgressByEnrollment(Long enrollmentId) {
        logger.info("Fetching progress for enrollment ID: {}", enrollmentId);
        List<EntityModel<ProgressDTO>> progressRecords = progressRepository.findByEnrollmentId(enrollmentId)
            .stream()
            .map(progressMapper::toDTO)
            .map(assembler::toModel)
            .collect(Collectors.toList());

        return CollectionModel.of(progressRecords,
            linkTo(methodOn(ProgressController.class).getProgressByEnrollment(enrollmentId)).withSelfRel());
    }

    @Override
    public ResponseEntity<?> addProgress(ProgressDTO progressDTO) {
        logger.info("Adding progress for enrollment ID: {}", progressDTO.getEnrollmentId());
        Enrollment enrollment = enrollmentRepository.findById(progressDTO.getEnrollmentId())
            .orElseThrow(() -> new ResourceNotFoundException("Enrollment with ID " + progressDTO.getEnrollmentId() + " not found."));

        EntityModel<CourseContentDto> contentModel = courseContentClient.getCourseContent(progressDTO.getCourseContentId());
        CourseContentDto courseContent = contentModel.getContent();

        if (courseContent == null) {
            throw new ResourceNotFoundException("CourseContent with ID " + progressDTO.getCourseContentId() + " not found.");
        }

        double progressValue = calculateProgress(progressDTO.getCompletedTasks(), progressDTO.getTotalTasks());

        Progress progress = new Progress(
            enrollment,
            progressDTO.getCourseContentId(),
            progressValue,
            "Progress added"
        );
        progress.setCompletedTasks(progressDTO.getCompletedTasks());
        progress.setTotalTasks(progressDTO.getTotalTasks());
        progress.setUpdatedAt(LocalDateTime.now());

        progressRepository.save(progress);
        return ResponseEntity.ok(progressMapper.toDTO(progress));
    }

    @Override
    public ResponseEntity<?> deleteProgress(Long progressId) {
        logger.info("Deleting progress with ID: {}", progressId);
        return progressRepository.findById(progressId)
            .map(progress -> {
                progressRepository.delete(progress);
                return ResponseEntity.ok().body("Progress record deleted successfully.");
            })
            .orElseThrow(() -> new ResourceNotFoundException("Progress with ID " + progressId + " not found."));
    }

    @Override
    public ResponseEntity<?> updateProgress(Long enrollmentId, double progressValue, Long courseContentId) {
        logger.info("Updating progress for enrollment ID: {}, course content ID: {}", enrollmentId, courseContentId);

        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
            .orElseThrow(() -> new ResourceNotFoundException("Enrollment with ID " + enrollmentId + " not found."));

        EntityModel<CourseContentDto> contentModel = courseContentClient.getCourseContent(courseContentId);
        CourseContentDto courseContent = contentModel.getContent();

        if (courseContent == null) {
            throw new ResourceNotFoundException("CourseContent with ID " + courseContentId + " not found.");
        }

        double calculatedProgress = calculateProgress(progressValue, 100);

        Progress progress = new Progress(
            enrollment,
            courseContentId,
            calculatedProgress,
            "Progress updated"
        );
        progress.setCompletedTasks(progressValue);
        progress.setTotalTasks(100);
        progress.setUpdatedAt(LocalDateTime.now());

        progressRepository.save(progress);
        enrollment.getProgressRecords().add(progress);
        enrollmentRepository.save(enrollment);

        return ResponseEntity.ok(enrollmentMapper.toDTO(enrollment));
    }

    private double calculateProgress(double completedTasks, double totalTasks) {
        if (totalTasks == 0) {
            throw new IllegalArgumentException("Total tasks cannot be zero.");
        }
        return (completedTasks / totalTasks) * 100.0;
    }
}
