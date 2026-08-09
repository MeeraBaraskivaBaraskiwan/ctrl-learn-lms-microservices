package com.example.course_service.CourseInstructors;

import org.springframework.stereotype.Component;

import com.example.course_service.Courses.Course;


@Component
public class CourseInstructorMapper {

    public CourseInstructorDTO toDTO(CourseInstructor courseInstructor) {
        if (courseInstructor == null) return null;

        CourseInstructorDTO dto = new CourseInstructorDTO();
        dto.setId(courseInstructor.getId());
        dto.setInstructorId(courseInstructor.getInstructorId());
        dto.setCourseId(courseInstructor.getCourse().getId());
        dto.setSemester(courseInstructor.getSemester());
        dto.setSectionNumber(courseInstructor.getSectionNumber());

        return dto;
    }

    public CourseInstructor toEntity(CourseInstructorDTO dto, Long instructorId, Course course) {
        if (dto == null || instructorId == null || course == null) return null;

        return new CourseInstructor(instructorId, course, dto.getSemester(), dto.getSectionNumber());
    }
}
