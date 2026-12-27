package com.example.demo.repositories;

import com.example.demo.models.ProfilePhoto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfilePhotoRepo extends JpaRepository<ProfilePhoto, Integer> {
}
