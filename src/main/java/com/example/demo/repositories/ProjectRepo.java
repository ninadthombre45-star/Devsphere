package com.example.demo.repositories;

import com.example.demo.models.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepo extends JpaRepository<Project,Integer> {
    List<Project> findByUser_Id(Integer userId);

    long countByUser_Id(Integer userId);

    long countByUser_IdAndStatus(Integer userId, String status);
}
