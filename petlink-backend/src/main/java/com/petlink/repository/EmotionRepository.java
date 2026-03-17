package com.petlink.repository;

import com.petlink.entity.EmotionRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmotionRepository extends JpaRepository<EmotionRecord, Long> {

    Optional<EmotionRecord> findTopByPairIdAndUserIdOrderByCreatedAtDesc(String pairId, String userId);
}
