
package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProfileResponseDto {

    private Integer id;
    private String username;
    private String email;
    private String fullName;
    private String bio;
    private String backgroundTheme;
    private LocalDateTime createdAt;
    private String skills;
}
