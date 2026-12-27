package com.example.demo.repositories;

import com.example.demo.models.Diary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DiaryRepo extends JpaRepository<Diary, Integer> {

    List<Diary> findByUser_IdOrderByCreatedAtDesc(Integer userId);

    Optional<Diary> findByIdAndUser_Id(Integer id, Integer userId);

    long countByUser_Id(Integer userId);
}
