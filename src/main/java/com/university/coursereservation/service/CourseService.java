package com.university.coursereservation.service;

import com.university.coursereservation.entity.Course;
import com.university.coursereservation.entity.Enrollment;
import com.university.coursereservation.entity.User;
import com.university.coursereservation.repository.CourseRepository;
import com.university.coursereservation.repository.EnrollmentRepository;
import com.university.coursereservation.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseService {

    @Autowired
    private CourseRepository courseRepository;
    @Autowired
    private EnrollmentRepository enrollmentRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    // --- ADMIN DASHBOARD ---
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public void saveCourse(Course course) {
        String instructor = course.getInstructorUsername();

        // 🤖 Auto-create instructor account if it doesn't exist
        if (instructor != null && !instructor.isEmpty() && !userRepository.findByUsername(instructor).isPresent()) {
            User newUser = new User();
            newUser.setUsername(instructor);
            newUser.setPassword(passwordEncoder.encode("pass123")); // Default password
            newUser.setRole("ROLE_INSTRUCTOR");
            userRepository.save(newUser);
            System.out.println("🤖 Auto-created instructor account for: " + instructor);
        }

        courseRepository.save(course);
    }

    public void deleteCourse(Long id) {
        courseRepository.deleteById(id);
    }


    // --- PROFESSOR ACTIONS ---
    public List<Course> getCoursesByProfessor(String username) {
        return courseRepository.findByInstructorUsername(username);
    }

    public Course getCourseById(Long id) {
        return courseRepository.findById(id).orElse(null);
    }

    public void updateCourseMaterials(Long courseId, String materials, String assignment) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        course.setMaterials(materials);
        course.setAssignment(assignment);

        courseRepository.save(course); // Persists to MySQL
    }


    // --- STUDENT DASHBOARD & ACTIONS ---
    public boolean enrollStudent(String username, Long courseId) {
        Course course = getCourseById(courseId);
        if (course != null && course.hasSeats()
                && !enrollmentRepository.existsByStudentUsernameAndCourseId(username, courseId)) {
            Enrollment e = new Enrollment();
            e.setStudentUsername(username);
            e.setCourseId(courseId);
            enrollmentRepository.save(e);

            course.setEnrolledCount(course.getEnrolledCount() + 1);
            courseRepository.save(course);
            return true;
        }
        return false;
    }

    public List<Course> getEnrolledCoursesForStudent(String username) {
        // Queries enrollment table to find student's personal list
        return enrollmentRepository.findCoursesByStudentUsername(username);
    }

    public List<Course> getAvailableCoursesForStudent(String username) {
        List<Course> all = courseRepository.findAll();
        List<Course> enrolled = getEnrolledCoursesForStudent(username);

        // Subtracts enrolled items from overall marketplace
        all.removeAll(enrolled);
        return all;
    }
}