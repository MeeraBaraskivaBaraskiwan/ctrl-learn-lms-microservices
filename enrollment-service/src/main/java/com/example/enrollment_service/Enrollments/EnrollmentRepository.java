package com.example.enrollment_service.Enrollments;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;


public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {


  boolean existsByStudentIdAndCourseIdAndSemesterAndSectionNumber(Long studentId, Long courseId, String semester, int sectionNumber);

    List<Enrollment> findAllByStudentId(Long studentId);
    List<Enrollment> findAllByCourseId(Long courseId);

    Optional<Enrollment> findByStudentIdAndCourseIdAndSemesterAndSectionNumber(Long studentId, Long courseId, String semester, int sectionNumber);
}