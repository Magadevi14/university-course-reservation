package com.university.coursereservation.controller;

import com.university.coursereservation.entity.Course;
import com.university.coursereservation.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class AppController {

    @Autowired
    private CourseService courseService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/router")
    public String roleRouter(Authentication auth) {
        String role = auth.getAuthorities().toString();
        if (role.contains("ROLE_ADMIN"))
            return "redirect:/admin/dashboard";
        if (role.contains("ROLE_INSTRUCTOR"))
            return "redirect:/instructor/dashboard";
        return "redirect:/student/dashboard";
    }

    @GetMapping("/admin/dashboard")
    public String adminDash(Model model) {
        model.addAttribute("courses", courseService.getAllCourses());
        return "admin-dash";
    }

    @PostMapping("/admin/course/save")
    public String adminSave(@ModelAttribute Course course) {
        courseService.saveCourse(course);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/admin/course/delete/{id}")
    public String adminDelete(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/instructor/dashboard")
    public String profDash(Authentication auth, Model model) {
        model.addAttribute("courses", courseService.getCoursesByProfessor(auth.getName()));
        return "prof-dash";
    }

    @PostMapping("/instructor/course/update")
    @ResponseBody
    public String profUpdate(@RequestParam Long id, @RequestParam String materials, @RequestParam String assignment) {
        Course c = courseService.getCourseById(id);
        if (c != null) {
            c.setMaterials(materials);
            c.setAssignment(assignment);
            courseService.saveCourse(c);
            return "SUCCESS"; 
        }
        return "FAILURE";
    }

    @GetMapping("/student/dashboard")
    public String studentDash(Authentication auth, Model model) {
        String username = auth.getName();

        List<Course> enrolled = courseService.getEnrolledCoursesForStudent(username);
        List<Course> available = courseService.getAvailableCoursesForStudent(username);

        model.addAttribute("enrolledCourses", enrolled);
        model.addAttribute("availableCourses", available);

        return "student-dash";
    }

    @PostMapping("/student/enroll")
    public String studentEnroll(Authentication auth, @RequestParam("courseId") Long courseId) {
        courseService.enrollStudent(auth.getName(), courseId);
        return "redirect:/student/dashboard";
    }
}