package com.example.course_service;

import com.example.course_service.Courses.Course;
import com.example.course_service.Courses.CourseRepository;
import com.example.course_service.CourseInstructors.CourseInstructor;
import com.example.course_service.CourseInstructors.CourseInstructorRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LoadDatabase {

    private static final Logger log = LoggerFactory.getLogger(LoadDatabase.class);

    @Bean
    CommandLineRunner initDatabase(CourseRepository courseRepository, CourseInstructorRepository instructorRepo) {
        return args -> {
            Course course1 = new Course("Java Programming", "CS101", "Learn Java from basics to OOP.", 3);
            Course course2 = new Course("Data Structures", "CS102", "Core data structures like stacks, queues, trees.", 4);
            Course course3 = new Course("Databases", "CS103", "Intro to SQL, ERDs, and RDBMS.", 3);

            courseRepository.save(course1);
            courseRepository.save(course2);
            courseRepository.save(course3);

            log.info("Preloaded " + course1.getName());
            log.info("Preloaded " + course2.getName());
            log.info("Preloaded " + course3.getName());

            CourseInstructor instructor1 = new CourseInstructor(1L, course1, "Spring 2025", 1);
            CourseInstructor instructor2 = new CourseInstructor(2L, course2, "Spring 2025", 1);
            CourseInstructor instructor3 = new CourseInstructor(3L, course3, "Spring 2025", 2);

            instructorRepo.save(instructor1);
            instructorRepo.save(instructor2);
            instructorRepo.save(instructor3);

            log.info("Preloaded instructor assignments for courses.");
        };
    }
}