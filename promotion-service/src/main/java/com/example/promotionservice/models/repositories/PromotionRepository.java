package com.example.promotionservice.models.repositories;

import com.example.promotionservice.models.entities.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PromotionRepository extends JpaRepository<Promotion, Long> {
}
