package com.example.demo.controllers;

import com.example.demo.dto.CreateDiaryDto;
import com.example.demo.dto.DiaryResponseDto;
import com.example.demo.models.Diary;
import com.example.demo.models.User;
import com.example.demo.repositories.DiaryRepo;
import com.example.demo.repositories.UserRepo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/diary")
@CrossOrigin
public class DiaryController {

    @Autowired
    DiaryRepo diaryRepo;

    @Autowired
    UserRepo userRepo;


    // CREATE DIARY ENTRY
    @PostMapping
    public String createDiary(@RequestBody CreateDiaryDto dto) {



        User user = userRepo.findById(dto.getUserId()).orElse(null);

        if (user == null) {
            return "User Not Found";
        }

        Diary diary = new Diary();

        diary.setTitle(dto.getTitle());
        diary.setCategory(dto.getCategory());
        diary.setNote(dto.getNote());

        diary.setCreatedAt(LocalDateTime.now());
        diary.setUpdatedAt(LocalDateTime.now());

        diary.setUser(user);

        diaryRepo.save(diary);

        return "Diary Entry Created Successfully";
    }


    // GET ALL DIARY ENTRIES OF A USER
    @GetMapping("/user/{userId}")
    public List<DiaryResponseDto> getMyDiary(@PathVariable Integer userId) {

        List<Diary> diaries =
                diaryRepo.findByUser_IdOrderByCreatedAtDesc(userId);

        return diaries.stream().map(diary -> {

            DiaryResponseDto dto = new DiaryResponseDto();

            dto.setId(diary.getId());
            dto.setTitle(diary.getTitle());
            dto.setCategory(diary.getCategory());
            dto.setNote(diary.getNote());
            dto.setCreatedAt(diary.getCreatedAt());
            dto.setUpdatedAt(diary.getUpdatedAt());

            return dto;

        }).toList();
    }


    // UPDATE DIARY ENTRY
    @PutMapping("/{entryId}")
    public String updateDiary(
            @PathVariable Integer entryId,
            @RequestParam Integer userId,
            @RequestBody CreateDiaryDto dto) {

        Diary diary = diaryRepo
                .findByIdAndUser_Id(entryId, userId)
                .orElse(null);

        if (diary == null) {
            return "Diary Entry Not Found";
        }

        diary.setTitle(dto.getTitle());
        diary.setCategory(dto.getCategory());
        diary.setNote(dto.getNote());

        diary.setUpdatedAt(LocalDateTime.now());

        diaryRepo.save(diary);

        return "Diary Entry Updated Successfully";
    }


    // DELETE DIARY ENTRY
    @DeleteMapping("/{entryId}")
    public String deleteDiary(
            @PathVariable Integer entryId,
            @RequestParam Integer userId) {

        Diary diary = diaryRepo
                .findByIdAndUser_Id(entryId, userId)
                .orElse(null);

        if (diary == null) {
            return "Diary Entry Not Found";
        }

        diaryRepo.delete(diary);

        return "Diary Entry Deleted Successfully";
    }
}