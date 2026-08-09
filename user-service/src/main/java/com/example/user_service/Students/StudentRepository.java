package com.example.user_service.Students;



import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByStudentId(String studentId);
    
    @EntityGraph(attributePaths = {"user", "user.role"})
    Page<Student> findAll(Pageable pageable);
    
    Optional<Student> findByUser_Id(Long userId); 
}