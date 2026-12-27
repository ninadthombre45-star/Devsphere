package com.example.demo.dto;

import lombok.Data;

@Data
public class CreateProjectDto {

    String projectName;
    String description;
    String techStack;
    String status;
    Integer userId;

}