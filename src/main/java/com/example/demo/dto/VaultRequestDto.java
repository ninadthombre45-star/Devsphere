
package com.example.demo.dto;

import lombok.Data;

@Data
public class VaultRequestDto {

    private String title;
    private String category;
    private String website;
    private String username;
    private String password;
    private String note;
    private Integer userId;
}
