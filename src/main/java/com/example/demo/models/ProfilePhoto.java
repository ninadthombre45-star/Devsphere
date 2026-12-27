package com.example.demo.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProfilePhoto {

    @Id
    Integer userId;

    @Column(nullable = false)
    String contentType;

    @Lob
    @Column(nullable = false, length = 2 * 1024 * 1024)
    byte[] data;
}
