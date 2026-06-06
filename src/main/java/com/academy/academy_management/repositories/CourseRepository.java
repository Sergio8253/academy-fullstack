package com.academy.academy_management.repositories;

import com.academy.academy_management.models.Course;
import com.academy.academy_management.models.Professor;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByProfessor(Professor professor);
}
