
package com.example.demo.repositories;

import com.example.demo.models.Vault;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VaultRepo extends JpaRepository<Vault, Integer> {

    List<Vault> findByUser_Id(Integer userId);

    Optional<Vault> findByIdAndUser_Id(Integer id, Integer userId);

    long countByUser_Id(Integer userId);
}
