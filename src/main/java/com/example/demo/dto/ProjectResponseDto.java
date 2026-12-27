package com.example.demo.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ProjectResponseDto {

    Integer id;
    String projectName;
    String description;
    String techStack;
    String status;
    LocalDateTime createdAt;

}