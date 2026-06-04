package com.srm.parking.smart.repository;

import com.srm.parking.smart.entity.AiPrediction;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AiPredictionRepository extends JpaRepository<AiPrediction, Long> {
    List<AiPrediction> findTop20ByOrderByPredictionTimeDesc();
}
