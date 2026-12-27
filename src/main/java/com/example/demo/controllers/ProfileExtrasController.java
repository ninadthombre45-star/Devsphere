package com.example.demo.controllers;

import com.example.demo.dto.ProfileStatsDto;
import com.example.demo.dto.SkillsDto;
import com.example.demo.models.ProfilePhoto;
import com.example.demo.models.User;
import com.example.demo.repositories.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/profile/{userId}")
@CrossOrigin
public class ProfileExtrasController {

    @Autowired UserRepo userRepo;
    @Autowired ProjectRepo projectRepo;
    @Autowired DiaryRepo diaryRepo;
    @Autowired VaultRepo vaultRepo;
    @Autowired ChatMessageRepo chatMessageRepo;
    @Autowired ProfilePhotoRepo photoRepo;

    // COUNTS FOR DASHBOARD AND PROFILE
    @GetMapping("/stats")
    public ResponseEntity<?> stats(@PathVariable Integer userId) {
        if (!userRepo.existsById(userId)) {
            return ResponseEntity.status(404).body("User not found");
        }
        return ResponseEntity.ok(new ProfileStatsDto(
                projectRepo.countByUser_Id(userId),
                projectRepo.countByUser_IdAndStatus(userId, "Completed"),
                diaryRepo.countByUser_Id(userId),
                chatMessageRepo.countConnections(userId),
                vaultRepo.countByUser_Id(userId),
                chatMessageRepo.countReceived(userId)));
    }

    // UPDATE SKILLS
    @PutMapping("/skills")
    public ResponseEntity<?> updateSkills(@PathVariable Integer userId,
                                          @RequestBody SkillsDto dto) {
        User user = userRepo.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.status(404).body("User not found");
        }

        List<String> clean = dto.getSkills() == null ? List.of() : dto.getSkills().stream()
                .filter(s -> s != null)
                .map(s -> s.replace(",", " ").trim())
                .filter(s -> !s.isEmpty())
                .distinct()
                .toList();

        String joined = String.join(",", clean);
        if (joined.length() > 1000) {
            return ResponseEntity.badRequest().body("Too many skills");
        }

        user.setSkills(joined);
        userRepo.save(user);
        return ResponseEntity.ok(clean);
    }

    // UPLOAD / CHANGE PHOTO
    @PostMapping("/photo")
    public ResponseEntity<?> uploadPhoto(@PathVariable Integer userId,
                                         @RequestParam("file") MultipartFile file) throws IOException {
        if (!userRepo.existsById(userId)) {
            return ResponseEntity.status(404).body("User not found");
        }
        if (file.isEmpty() || file.getSize() > 2 * 1024 * 1024) {
            return ResponseEntity.badRequest().body("Choose an image up to 2 MB");
        }

        byte[] data = file.getBytes();
        String type = detectType(data);
        if (type == null) {
            return ResponseEntity.badRequest().body("Only JPG, PNG or WEBP images are allowed");
        }

        photoRepo.save(new ProfilePhoto(userId, type, data));
        return ResponseEntity.ok("Photo updated");
    }

    @GetMapping("/photo")
    public ResponseEntity<byte[]> getPhoto(@PathVariable Integer userId) {
        return photoRepo.findById(userId)
                .map(p -> ResponseEntity.ok()
                        .cacheControl(CacheControl.noStore())
                        .contentType(MediaType.parseMediaType(p.getContentType()))
                        .body(p.getData()))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/photo")
    public ResponseEntity<?> deletePhoto(@PathVariable Integer userId) {
        if (photoRepo.existsById(userId)) {
            photoRepo.deleteById(userId);
        }
        return ResponseEntity.ok("Photo removed");
    }

    // Check the file's real bytes, not just its name
    private String detectType(byte[] d) {
        if (d.length < 12) return null;
        if ((d[0] & 0xFF) == 0xFF && (d[1] & 0xFF) == 0xD8) return "image/jpeg";
        if ((d[0] & 0xFF) == 0x89 && d[1] == 'P' && d[2] == 'N' && d[3] == 'G') return "image/png";
        if (d[0] == 'R' && d[1] == 'I' && d[2] == 'F' && d[3] == 'F'
                && d[8] == 'W' && d[9] == 'E' && d[10] == 'B' && d[11] == 'P') return "image/webp";
        return null;
    }
}
