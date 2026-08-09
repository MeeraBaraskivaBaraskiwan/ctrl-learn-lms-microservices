package com.example.course_service.CourseInstructors;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.course_service.Courses.Course;

public interface CourseInstructorRepository extends JpaRepository<CourseInstructor, Long> {

     //to Check if an instructor is already assigned to a specific course, semester, and section
/*   boolean existsByInstructorIdAndCourseAndSemesterAndSectionNumber(Long instructorId, Course course, String semester, int sectionNumber);

    Optional<CourseInstructor> findByInstructorAndCourseAndSemesterAndSectionNumber(Long instructorId, Course course, String semester, int sectionNumber);
 */   
boolean existsByInstructorIdAndCourseAndSemesterAndSectionNumber(
        Long instructorId,
        Course course,
        String semester,
        int sectionNumber
    );

    /**
     * Find the specific assignment if needed.
     */
    Optional<CourseInstructor> findByInstructorIdAndCourseAndSemesterAndSectionNumber(
        Long instructorId,
        Course course,
        String semester,
        int sectionNumber
    );

 List<CourseInstructor> findByCourseId(Long courseId);
    List<CourseInstructor> findByInstructorId(Long instructorId);

}
