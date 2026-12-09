package com.studywithmochi.backend.progress;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProgressRepository extends JpaRepository<Progress, Long> {

    Optional<Progress> findByUserId(Long userId);

    // Atomic "create if missing": safe even if two requests run at the same time
    @Modifying
    @Query(
        value = "INSERT INTO progress (user_id, total_study_minutes, focus_energy) " +
                "VALUES (:userId, 0, 0) " +
                "ON CONFLICT (user_id) DO NOTHING",
        nativeQuery = true
    )
    void insertIfMissing(@Param("userId") Long userId);
}