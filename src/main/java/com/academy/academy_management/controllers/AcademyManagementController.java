package com.academy.academy_management.controllers;

import com.academy.academy_management.models.*;
import com.academy.academy_management.services.AcademyManagementService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.academy.academy_management.dto.CourseRequest;
import com.academy.academy_management.dto.EnrollmentRequest;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AcademyManagementController {
    private final AcademyManagementService service;

    public AcademyManagementController(AcademyManagementService service) {
        this.service = service;
    }

    // --- STUDENTS ---
    @PostMapping("/students")
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        Student createdStudent = service.addStudent(student.getName(), student.getEmail(), student.getPhone());
        return ResponseEntity.ok(createdStudent);
    }

    @GetMapping("/students")
    public ResponseEntity<List<Student>> getStudents() {
        return ResponseEntity.ok(service.getAllStudents());
    }

    @GetMapping("/students/{id}")
    public ResponseEntity<Student> getStudent(@PathVariable Long id) {
        return service.getStudentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/students/{id}")
    public ResponseEntity<Student> updateStudent(@PathVariable Long id, @RequestBody Student student) {
        Student updatedStudent = service.updateStudent(id, student.getName(), student.getEmail(), student.getPhone());
        return updatedStudent != null ? ResponseEntity.ok(updatedStudent) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/students/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        return service.deleteStudent(id) ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }

    // --- COURSES ---
    @PostMapping("/courses")
    public ResponseEntity<Course> createCourse(@RequestBody CourseRequest courseDTO) {
        Course createdCourse = service.addCourse(
            courseDTO.getName(),
            courseDTO.getDescription(),
            courseDTO.getDuration(),
            courseDTO.getSchedule(),
            courseDTO.getImage(),
            courseDTO.getProfessorId()
        );
        return ResponseEntity.ok(createdCourse);
    }


    @GetMapping("/courses")
    public ResponseEntity<List<Course>> getCourses() {
        return ResponseEntity.ok(service.getAllCourses());
    }

    @GetMapping("/courses/{id}")
    public ResponseEntity<Course> getCourse(@PathVariable Long id) {
        return service.getCourseById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/courses/{id}")
    public ResponseEntity<Course> updateCourse(@PathVariable Long id, @RequestBody CourseRequest courseDTO) {
        Course updatedCourse = service.updateCourse(id, 
        courseDTO.getName(), 
        courseDTO.getDescription(), 
        courseDTO.getDuration(), 
        courseDTO.getSchedule(),
        courseDTO.getImage(),
        courseDTO.getProfessorId());

        return updatedCourse != null ? ResponseEntity.ok(updatedCourse) : ResponseEntity.notFound().build();
    }

    @PatchMapping("/courses/{courseId}/assign-professor/{professorId}")
    public ResponseEntity<Course> assignProfessorToCourse(
            @PathVariable Long courseId,
            @PathVariable Long professorId) {
        Course updatedCourse = service.assignProfessorToCourse(courseId, professorId);
        return updatedCourse != null ? ResponseEntity.ok(updatedCourse) : ResponseEntity.notFound().build();
    }


    @DeleteMapping("/courses/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        return service.deleteCourse(id) ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }

    // --- PROFESSORS ---
    
    @PostMapping("/professors")
    public ResponseEntity<Professor> createProfessor(@RequestBody Professor professor) {
        Professor createdProfessor = service.addProfessor(professor.getName(), professor.getEmail(), professor.getExpertise(), professor.getDescription(), professor.getImage());
        return ResponseEntity.ok(createdProfessor);
    }

    @GetMapping("/professors")
    public ResponseEntity<List<Professor>> getProfessors() {
        List<Professor> professors = service.getAllProfessors();
        return ResponseEntity.ok(professors);
    }

    @GetMapping("/professors/{id}")
    public ResponseEntity<Professor> getProfessor(@PathVariable Long id) {
        return service.getProfessorById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PatchMapping("/professors/{id}")
    public ResponseEntity<Professor> updateProfessor(@PathVariable Long id, @RequestBody Professor professor) {
        Professor updatedProfessor = service.updateProfessor(id, professor.getName(), professor.getEmail(), professor.getExpertise(), professor.getDescription(), professor.getImage());
        return updatedProfessor != null ? ResponseEntity.ok(updatedProfessor) : ResponseEntity.notFound().build();
    }


    @DeleteMapping("/professors/{id}")
    public ResponseEntity<Void> deleteProfessor(@PathVariable Long id) {
        return service.deleteProfessor(id) ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }

    // --- ENROLLMENTS ---
    
    @PostMapping("/enrollments")
    public ResponseEntity<Enrollment> enrollStudentToCourse(@RequestBody EnrollmentRequest request) {
        Enrollment enrollment = service.enrollStudentToCourse(request.getStudentId(), request.getCourseId());
        return ResponseEntity.ok(enrollment);
    }


    @GetMapping("/enrollments")
    public ResponseEntity<List<Enrollment>> getEnrollments() {
        return ResponseEntity.ok(service.getAllEnrollments());
    }

    @GetMapping("/enrollments/{id}")
    public ResponseEntity<Enrollment> getEnrollment(@PathVariable Long id) {
        return service.getEnrollmentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/enrollments/{id}/finish")
    public ResponseEntity<Enrollment> finishEnrollment(@PathVariable Long id, @RequestParam String note) {
        try {
            Enrollment updated = service.finishEnrollment(id, note);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
