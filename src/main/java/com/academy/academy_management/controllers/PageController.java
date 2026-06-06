package com.academy.academy_management.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestParam;


@Controller
public class PageController {

    @GetMapping("/students")
    public String serveStudentsPage() {
        return "forward:/students-crud.html";
    }

    @GetMapping("/courses")
    public String serveCoursesPage() {
        return "forward:/courses-crud.html";
    }

    @GetMapping("/professors")
    public String serveProfessorsPage() {
        return "forward:/professors-crud.html";
    }

    @GetMapping("/home")
    public String serveHomePage() {
        return "forward:/index.html";
    }
    
    @GetMapping("/about_us")
    public String serveAboutUsPage() {
        return "forward:/professors_about_us.html";
    }
    
}
