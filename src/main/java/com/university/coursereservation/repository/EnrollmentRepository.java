package com.university.coursereservation.repository;

import com.university.coursereservation.entity.Enrollment;
import com.university.coursereservation.entity.Course; // 👈 Import Course
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query; // 👈 Import Query
import org.springframework.data.repository.query.Param; // 👈 Import Param
import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    
    boolean existsByStudentUsernameAndCourseId(String user, Long courseId);

    // 🚀 THE FIX: This query tells Spring Data JPA exactly how to find courses for a student!
    @Query("SELECT c FROM Course c JOIN Enrollment e ON c.id = e.courseId WHERE e.studentUsername = :username")
    List<Course> findCoursesByStudentUsername(@Param("username") String username);
}