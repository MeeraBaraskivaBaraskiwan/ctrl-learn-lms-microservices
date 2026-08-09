package com.example.user_service;

import com.example.user_service.Instructors.Instructor;
import com.example.user_service.Instructors.InstructorRepository;
import com.example.user_service.Students.Student;
import com.example.user_service.Students.StudentRepository;
import com.example.user_service.Users.Role;
import com.example.user_service.Users.RoleRepository;
import com.example.user_service.Users.User;
import com.example.user_service.Users.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class LoadDatabase {

    @Bean
    CommandLineRunner initDatabase(
            RoleRepository roleRepo,
            UserRepository userRepo,
            StudentRepository studentRepo,
            InstructorRepository instructorRepo,
            PasswordEncoder encoder) {
        return args -> {
            // 1) Seed roles
            Role adminRole      = roleRepo.save(new Role("ROLE_ADMIN"));
            Role instructorRole = roleRepo.save(new Role("ROLE_INSTRUCTOR"));
            Role studentRole    = roleRepo.save(new Role("ROLE_STUDENT"));

            // 2) Seed users
            userRepo.save(new User("user1@example.com", "First1", "Last1",
                    encoder.encode("password1"), studentRole));
            userRepo.save(new User("user2@example.com", "First2", "Last2",
                    encoder.encode("password2"), instructorRole));
            userRepo.save(new User("user3@example.com", "First3", "Last3",
                    encoder.encode("password3"), adminRole));
            userRepo.save(new User("user4@example.com", "First4", "Last4",
                    encoder.encode("password4"), studentRole));
            userRepo.save(new User("user5@example.com", "First5", "Last5",
                    encoder.encode("password5"), studentRole));

            // 3) Seed students
            User u1 = userRepo.findByEmail("user1@example.com").orElseThrow();
            studentRepo.save(new Student(u1, "S2025001", "Computer Science"));

            User u4 = userRepo.findByEmail("user4@example.com").orElseThrow();
            studentRepo.save(new Student(u4, "S2025002", "Mathematics"));

            // 4) Seed instructors
            User u2 = userRepo.findByEmail("user2@example.com").orElseThrow();
            instructorRepo.save(new Instructor(u2,
                    "I2025001", "Engineering", "Software Engineering"));

            User u3 = userRepo.findByEmail("user3@example.com").orElseThrow();
            instructorRepo.save(new Instructor(u3,
                    "I2025002", "Business", "Management"));

                    User u6 = userRepo.save(new User(
    "user6@example.com",
    "First6",   
    "Last6",   
    encoder.encode("password6"),
    instructorRole  
));
        };
    }
}
