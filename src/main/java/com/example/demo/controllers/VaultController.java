
package com.example.demo.controllers;

import com.example.demo.dto.VaultRequestDto;
import com.example.demo.dto.VaultResponseDto;
import com.example.demo.models.User;
import com.example.demo.models.Vault;
import com.example.demo.repositories.UserRepo;
import com.example.demo.repositories.VaultRepo;
import com.example.demo.services.EncryptionService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/vault")
@CrossOrigin(origins = "*")
public class VaultController {

    private final VaultRepo vaultRepo;
    private final UserRepo userRepo;
    private final EncryptionService encryptionService;

    public VaultController(
            VaultRepo vaultRepo,
            UserRepo userRepo,
            EncryptionService encryptionService) {

        this.vaultRepo = vaultRepo;
        this.userRepo = userRepo;
        this.encryptionService = encryptionService;
    }

    // CREATE VAULT ITEM
    @PostMapping
    public ResponseEntity<?> createVaultItem(
            @RequestBody VaultRequestDto dto) {

        User user = userRepo.findById(dto.getUserId())
                .orElse(null);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("User not found");
        }

        if (dto.getTitle() == null || dto.getTitle().isBlank()
                || dto.getCategory() == null || dto.getCategory().isBlank()
                || dto.getPassword() == null || dto.getPassword().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Title, category and password are required");
        }

        Vault vault = new Vault();

        vault.setTitle(dto.getTitle());
        vault.setCategory(dto.getCategory());
        vault.setWebsite(dto.getWebsite());
        vault.setUsername(dto.getUsername());
        vault.setEncryptedPassword(
                encryptionService.encrypt(dto.getPassword())
        );
        vault.setNote(dto.getNote());
        vault.setUser(user);

        LocalDateTime now = LocalDateTime.now();
        vault.setCreatedAt(now);
        vault.setUpdatedAt(now);

        Vault saved = vaultRepo.save(vault);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponseDto(saved));
    }

    // GET ALL ITEMS FOR A USER
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<VaultResponseDto>> getUserVaultItems(
            @PathVariable Integer userId) {

        List<VaultResponseDto> items = vaultRepo.findByUser_Id(userId)
                .stream()
                .map(this::toResponseDto)
                .toList();

        return ResponseEntity.ok(items);
    }

    // UPDATE VAULT ITEM
    @PutMapping("/{itemId}")
    public ResponseEntity<?> updateVaultItem(
            @PathVariable Integer itemId,
            @RequestParam Integer userId,
            @RequestBody VaultRequestDto dto) {

        Vault vault = vaultRepo
                .findByIdAndUser_Id(itemId, userId)
                .orElse(null);

        if (vault == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Vault item not found");
        }

        if (dto.getTitle() == null || dto.getTitle().isBlank()
                || dto.getCategory() == null || dto.getCategory().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Title and category are required");
        }

        vault.setTitle(dto.getTitle());
        vault.setCategory(dto.getCategory());
        vault.setWebsite(dto.getWebsite());
        vault.setUsername(dto.getUsername());
        vault.setNote(dto.getNote());

        // Only replace the password if a new one was provided.
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            vault.setEncryptedPassword(
                    encryptionService.encrypt(dto.getPassword())
            );
        }

        vault.setUpdatedAt(LocalDateTime.now());

        Vault updated = vaultRepo.save(vault);

        return ResponseEntity.ok(toResponseDto(updated));
    }

    // DELETE VAULT ITEM
    @DeleteMapping("/{itemId}")
    public ResponseEntity<?> deleteVaultItem(
            @PathVariable Integer itemId,
            @RequestParam Integer userId) {

        Vault vault = vaultRepo
                .findByIdAndUser_Id(itemId, userId)
                .orElse(null);

        if (vault == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Vault item not found");
        }

        vaultRepo.delete(vault);

        return ResponseEntity.ok("Successfully deleted");
    }

    // CONVERT ENTITY TO SAFE RESPONSE DTO
    private VaultResponseDto toResponseDto(Vault vault) {

        return new VaultResponseDto(
                vault.getId(),
                vault.getTitle(),
                vault.getCategory(),
                vault.getWebsite(),
                vault.getUsername(),
                vault.getNote(),
                vault.getCreatedAt(),
                vault.getUpdatedAt()
        );
    }
}
