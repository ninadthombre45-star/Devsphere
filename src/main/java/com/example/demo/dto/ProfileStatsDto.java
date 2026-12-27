package com.example.demo.dto;

public record ProfileStatsDto(
        long projects,
        long completedProjects,
        long diaryEntries,
        long connections,
        long vaultItems,
        long messages) {
}
