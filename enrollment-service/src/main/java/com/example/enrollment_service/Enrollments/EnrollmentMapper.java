package com.example.enrollment_service.Enrollments;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.example.enrollment_service.Progress.ProgressDTO;
import com.example.enrollment_service.Enrollments.Enrollment;
import com.example.enrollment_service.Enrollments.EnrollmentDTO;

import com.example.enrollment_service.Enrollments.CourseContentClient;
import com.example.enrollment_service.Enrollments.CourseContentDto;
import com.example.enrollment_service.Progress.Progress;


@Component
public class EnrollmentMapper {

    public EnrollmentDTO toDTO(Enrollment enrollment) {
        if (enrollment == null) return null;

        EnrollmentDTO dto = new EnrollmentDTO();
        dto.setId(enrollment.getId());
        dto.setStudentId(enrollment.getStudentId());
        dto.setCourseId(enrollment.getCourseId());
        dto.setSemester(enrollment.getSemester());
        dto.setSectionNumber(enrollment.getSectionNumber());
        dto.setCompleted(enrollment.isCompleted());
        dto.setCurrentProgress(enrollment.getCurrentProgress());

        List<ProgressDTO> progressDTOs = enrollment.getProgressRecords().stream().map(progress -> {
            ProgressDTO progressDTO = new ProgressDTO();
            progressDTO.setId(progress.getId());
            progressDTO.setEnrollmentId(enrollment.getId());
            if (progress.getCourseContentId() != null) {
                    progressDTO.setCourseContentId(progress.getCourseContentId());
}

            progressDTO.setProgress(progress.getProgress());
            progressDTO.setCompletedTasks(progress.getCompletedTasks());
            progressDTO.setTotalTasks(progress.getTotalTasks());
            progressDTO.setUpdatedAt(progress.getUpdatedAt());
            return progressDTO;
        }).collect(Collectors.toList());

        dto.setProgressRecords(progressDTOs);
        return dto;
    }

    public Enrollment toEntity(EnrollmentDTO dto) {
        if (dto == null) return null;
        Enrollment enrollment = new Enrollment(dto.getStudentId(), dto.getCourseId(), dto.getSemester(), dto.getSectionNumber());
        enrollment.setCompleted(dto.isCompleted());
        enrollment.setCurrentProgress(dto.getCurrentProgress());
        return enrollment;
    }
}