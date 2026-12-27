package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DiaryResponseDto {

    Integer id;
    String title;
    String category;
    String note;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}