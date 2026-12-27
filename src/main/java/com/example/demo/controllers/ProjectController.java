package com.example.demo.controllers;

import com.example.demo.dto.CreateProjectDto;
import com.example.demo.dto.ProjectResponseDto;
import com.example.demo.models.Project;
import com.example.demo.models.User;
import com.example.demo.repositories.ProjectRepo;
import com.example.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@CrossOrigin
public class ProjectController {
    @Autowired
    ProjectRepo projectRepo;
    @Autowired
    UserRepo userRepo;
    @PostMapping("/createProject")
    public String createProject(@RequestBody CreateProjectDto dto)
    {
        User user = userRepo.findById(dto.getUserId()).orElse(null);
        if(user==null){
            return "User not found";
        }
        Project project=new Project();
        project.setProjectName(dto.getProjectName());
        project.setDescription(dto.getDescription());
        project.setTechStack(dto.getTechStack());
        project.setStatus(dto.getStatus());
        project.setCreatedAt(LocalDateTime.now());

        project.setUser(user);

        projectRepo.save(project);

        return "Project Created Successfully";
    }
    @GetMapping("/myProjects/{userId}")
    public List<ProjectResponseDto> getMyProjects(@PathVariable Integer userId) {

        List<Project> projects = projectRepo.findByUser_Id(userId);

        return projects.stream().map(project -> {

            ProjectResponseDto dto = new ProjectResponseDto();

            dto.setId(project.getId());
            dto.setProjectName(project.getProjectName());
            dto.setDescription(project.getDescription());
            dto.setTechStack(project.getTechStack());
            dto.setStatus(project.getStatus());
            dto.setCreatedAt(project.getCreatedAt());

            return dto;

        }).toList();
    }

}

