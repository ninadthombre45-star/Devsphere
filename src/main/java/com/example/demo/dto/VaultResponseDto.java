
package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VaultResponseDto {

    private Integer id;
    private String title;
    private String category;
    private String website;
    private String username;
    private String note;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
