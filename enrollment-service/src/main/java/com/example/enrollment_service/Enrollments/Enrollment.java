package com.example.enrollment_service.Enrollments;

import java.util.ArrayList;
import java.util.List;

import com.example.enrollment_service.Progress.Progress;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "enrollments", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"student_id", "course_id", "semester", "sectionNumber"})
   })


    public class Enrollment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @Column(nullable = false)
    private int sectionNumber;

    @Column(nullable = false)
    private String semester; 


    @Column(nullable = false)
    private boolean completed = false; 

    @Column(nullable = false)
    private double currentProgress = 0.0;

    @OneToMany(mappedBy = "enrollment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Progress> progressRecords  = new ArrayList<>();

    public void markAsCompleted() {
        this.completed = true;
    }


     public Enrollment(Long studentId, Long courseId, String semester, int sectionNumber) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.semester = semester;
        this.sectionNumber = sectionNumber;
        this.completed = false;
        this.currentProgress = 0.0;
    }
}