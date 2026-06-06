package com.academy.academy_management.dto;

public class CourseRequest {
    private String name;
    private String description;
    private String duration;
    private String schedule;
    private String image;
    private Long professorId;

    public CourseRequest() {}

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getDuration() {
        return duration;
    }

    public String getSchedule() {
        return schedule;
    }

    public String getImage() {
        return image;
    }

    public Long getProfessorId() {
        return professorId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public void setSchedule(String schedule) {
        this.schedule = schedule;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public void setProfessorId(Long professorId) {
        this.professorId = professorId;
    }
}
