package com.example.user_service.Instructors;



import com.example.user_service.Users.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "instructors", uniqueConstraints = {
    @UniqueConstraint(columnNames = "instructorId")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Instructor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(unique = true, nullable = false)
    private String instructorId;

    @Column(nullable = false)
    private String faculty;

    @Column(nullable = false)
    private String department;

    


    public Instructor(User user, String instructorId, String faculty, String department) {
        this.user = user;
        this.instructorId = instructorId;
        this.faculty = faculty;
        this.department = department;
    }

}

