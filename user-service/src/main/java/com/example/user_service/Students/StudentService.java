package com.example.user_service.Students;


import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;

public interface StudentService {
    CollectionModel<EntityModel<StudentDTO>> all(Pageable pageable);

    ResponseEntity<?> newStudent(StudentDTO newStudent);

    EntityModel<StudentDTO> one(Long id);

    ResponseEntity<?> updateStudent(StudentDTO newStudent, Long id);

    ResponseEntity<?> deleteStudent(Long id);

    EntityModel<StudentDTO> findByStudentId(String studentId);

}