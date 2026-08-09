package com.example.course_service.CourseInstructors;

import com.example.course_service.Courses.Course;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "course_instructors", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"instructor_id", "course_id", "semester", "sectionNumber"})
}) 
    public class CourseInstructor {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "instructor_id", nullable = false)
    private Long instructorId;

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(nullable = false)
    private String semester; 

    @Column(nullable = false)
    private int sectionNumber; 

    public CourseInstructor(Long instructorId, Course course, String semester, int sectionNumber) {
        this.instructorId = instructorId;
        this.course = course;
        this.semester = semester;
        this.sectionNumber = sectionNumber;
    }
}
