package com.academy.academy_management.services;

import com.academy.academy_management.models.*;
import com.academy.academy_management.repositories.*;

import ch.qos.logback.classic.Logger;
import jakarta.transaction.Transactional;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
public class AcademyManagementService {

    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ProfessorRepository professorRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    private static final Logger logger = (Logger) LoggerFactory.getLogger(AcademyManagementService.class);


    // --- STUDENTS ---
    public Student addStudent(String name, String email, Long phone) {
        if(name == null || name.trim().isEmpty() || email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Fill in all the required fields");
        }
        Student student = new Student(name, email, phone);
        return studentRepository.save(student);
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Optional<Student> getStudentById(Long id) {
        return studentRepository.findById(id);
    }

    public Student updateStudent(Long id, String name, String email, Long phone) {
        Optional<Student> optionalStudent = studentRepository.findById(id);
        if (optionalStudent.isPresent()) {
            Student student = optionalStudent.get();
            student.setName(name);
            student.setEmail(email);
            student.setPhone(phone);
            return studentRepository.save(student);
        }
        return null;
    }

    @Transactional
    public boolean deleteStudent(Long id) {
        Optional<Student> studentOptional = studentRepository.findById(id);
        if (studentOptional.isPresent()) {
            Student student = studentOptional.get();
            for (Enrollment enrollment : student.getEnrollments()) {
                logger.info("hasta aqui llega");
                enrollment.setStudent(null);
                logger.info("El estudiante es: {}", enrollment.getStudent());
                if (enrollment.getStatus() != EnrollmentStatus.FINISHED) {
                    enrollment.setStatus(EnrollmentStatus.FINISHED);
                    enrollment.setEndDate(LocalDate.now());
                    enrollment.setNote("The student has been removed");
                    enrollmentRepository.save(enrollment);
                } else {
                    enrollment.setNote("Both the student and the course have been removed");
                    enrollmentRepository.save(enrollment);
                }
            }
            studentRepository.delete(student);
            return true;
        }
        return false;
    }

    // --- COURSES ---
    public Course addCourse(String name, String description, String duration, String schedule, String image, Long professorId) {
        if (name == null || name.trim().isEmpty() || description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Fill in all the required fields");
        }
    
        Professor professor = null;
        if (professorId != null) {
            logger.info("Professor recibido: {}", professorId);
            professor = professorRepository.findById(professorId).orElse(null);
        } else {
            logger.info("Professor null");
        }
    
        Course course = new Course(name, description, duration, schedule, image, professor);
        return courseRepository.save(course);
    }    

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public Optional<Course> getCourseById(Long id) {
        return courseRepository.findById(id);
    }

    public Course updateCourse(Long id, String name, String description, String duration, String schedule, String image, Long professorId) {
        Optional<Course> optionalCourse = courseRepository.findById(id);
        if (optionalCourse.isPresent()) {
            Course course = optionalCourse.get();
            course.setName(name);
            course.setDescription(description);
            course.setDuration(duration);
            course.setSchedule(schedule);
            course.setImage(image);

            if (professorId != null) {
                Professor professor = professorRepository.findById(professorId).orElse(null);
                course.setProfessor(professor);
            }

            return courseRepository.save(course);
        }
        return null;
    }

    public Course assignProfessorToCourse(Long courseId, Long professorId) {
        Optional<Course> courseOpt = courseRepository.findById(courseId);
        Optional<Professor> professorOpt = professorRepository.findById(professorId);
    
        if (courseOpt.isPresent() && professorOpt.isPresent()) {
            Course course = courseOpt.get();
            course.setProfessor(professorOpt.get());
            return courseRepository.save(course);
        }
        return null;
    }
    

    @Transactional
    public boolean deleteCourse(Long id) {
        Optional<Course> courseOptional = courseRepository.findById(id);
        if (courseOptional.isPresent()) {
            Course course = courseOptional.get();
            for (Enrollment enrollment : course.getEnrollments()) {
                enrollment.setCourse(null);
                if (enrollment.getStatus() != EnrollmentStatus.FINISHED) {
                    enrollment.setStatus(EnrollmentStatus.FINISHED);
                    enrollment.setEndDate(LocalDate.now());
                    enrollment.setNote("The course has been removed");
                    enrollmentRepository.save(enrollment);
                } else {
                    enrollment.setNote("Both the student and the course have been removed");
                    enrollmentRepository.save(enrollment);
                }
            }
            courseRepository.delete(course);
            return true;
        }
        return false;
    }

    // --- PROFESSORS ---
    public Professor addProfessor(String name, String email, String expertise, String description, String image) {
        Professor professor = new Professor(name, email, expertise, description, image);
        return professorRepository.save(professor);
    }

    public List<Professor> getAllProfessors() {
        return professorRepository.findAll();
    }

    public Optional<Professor> getProfessorById(Long id) {
        return professorRepository.findById(id);
    }

    public Professor updateProfessor(Long id, String name, String email, String expertise, String description, String image) {
        Professor professor = professorRepository.findById(id).orElse(null);
        if (professor != null) {
            professor.setName(name);
            professor.setEmail(email);
            professor.setExpertise(expertise);
            professor.setDescription(description);
            professor.setImage(image);
            professorRepository.save(professor);
            return professor;
        }
        return null;
    }

    @Transactional
    public boolean deleteProfessor(Long id) {
        if (professorRepository.existsById(id)) { 
            List<Course> courses = courseRepository.findByProfessor(professorRepository.findById(id).get());

            for(Course course : courses){
                    course.setProfessor(null);
                    courseRepository.save(course);
            }

            professorRepository.deleteById(id);
            return true;
        }
        return false;
    }

    // --- ENROLLMENTS ---
    public Enrollment enrollStudentToCourse(Long studentId, Long courseId) {
        Student student = studentRepository.findById(studentId).orElseThrow(() -> new IllegalArgumentException("Student not found"));
        Course course = courseRepository.findById(courseId).orElseThrow(() -> new IllegalArgumentException("Course not found"));

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        enrollment.setStartDate(LocalDate.now());
        enrollment.setNote("Active.");

        return enrollmentRepository.save(enrollment);
    }

    public List<Enrollment> getAllEnrollments() {
        return enrollmentRepository.findAll();
    }

    public Optional<Enrollment> getEnrollmentById(Long id) {
        return enrollmentRepository.findById(id);
    }

    public Enrollment finishEnrollment(Long enrollmentId, String note) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new IllegalArgumentException("Enrollment not found"));

        enrollment.setStatus(EnrollmentStatus.FINISHED);
        enrollment.setEndDate(LocalDate.now());
        enrollment.setNote(note);

        return enrollmentRepository.save(enrollment);
    }

    public boolean deleteEnrollment(Long id) {
        if (enrollmentRepository.existsById(id)) {
            enrollmentRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
