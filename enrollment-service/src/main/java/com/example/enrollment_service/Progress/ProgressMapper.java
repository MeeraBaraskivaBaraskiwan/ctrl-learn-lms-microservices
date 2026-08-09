package com.example.enrollment_service.Progress;

import org.springframework.stereotype.Component;
import com.example.enrollment_service.Enrollments.Enrollment;


@Component
public class ProgressMapper {

    public ProgressDTO toDTO(Progress progress) {
        if (progress == null) return null;

        ProgressDTO dto = new ProgressDTO();
        dto.setId(progress.getId());
        dto.setEnrollmentId(progress.getEnrollment().getId());
        dto.setCourseContentId(progress.getCourseContentId());
        dto.setProgress(progress.getProgress());
        dto.setCompletedTasks(progress.getCompletedTasks());
        dto.setTotalTasks(progress.getTotalTasks());
        dto.setUpdatedAt(progress.getUpdatedAt());

        return dto;
    }

    public Progress toEntity(ProgressDTO dto, Enrollment enrollment) {
        if (dto == null || enrollment == null) return null;

        return new Progress(
            enrollment,
            dto.getCourseContentId(),
            dto.getProgress(),
            "Progress mapped"
        );
    }
}