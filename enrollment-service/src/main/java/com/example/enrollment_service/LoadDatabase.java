package com.example.enrollment_service;

import com.example.enrollment_service.Enrollments.Enrollment;
import com.example.enrollment_service.Enrollments.EnrollmentRepository;
import com.example.enrollment_service.Progress.Progress;
import com.example.enrollment_service.Progress.ProgressRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LoadDatabase {

    @Bean
    CommandLineRunner initDatabase(EnrollmentRepository enrollmentRepo, ProgressRepository progressRepo) {
        return args -> {
            Enrollment e1 = new Enrollment(1L, 101L, "Spring 2025", 1);
            Enrollment e2 = new Enrollment(2L, 102L, "Spring 2025", 1);

            enrollmentRepo.save(e1);
            enrollmentRepo.save(e2);

            Progress p1 = new Progress(e1, 1001L, 100, "Initial Load");
            p1.setCompletedTasks(1);
            p1.setTotalTasks(1);
            progressRepo.save(p1);

            Progress p2 = new Progress(e2, 1002L, 100, "Initial Load");
            p2.setCompletedTasks(1);
            p2.setTotalTasks(1);
            progressRepo.save(p2);
        };
    }
}
