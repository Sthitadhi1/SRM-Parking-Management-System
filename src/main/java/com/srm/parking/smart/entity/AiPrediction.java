package com.srm.parking.smart.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "ai_predictions")
public class AiPrediction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String zoneName;

    @Column(nullable = false)
    private LocalDateTime predictionTime;

    @Column(nullable = false)
    private double predictedOccupancyPercent;

    @Column(nullable = false)
    private double congestionScore;

    @Column(nullable = false, length = 40)
    private String peakWindow;

    @Column(nullable = false, length = 120)
    private String recommendation;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getZoneName() { return zoneName; }
    public void setZoneName(String zoneName) { this.zoneName = zoneName; }
    public LocalDateTime getPredictionTime() { return predictionTime; }
    public void setPredictionTime(LocalDateTime predictionTime) { this.predictionTime = predictionTime; }
    public double getPredictedOccupancyPercent() { return predictedOccupancyPercent; }
    public void setPredictedOccupancyPercent(double predictedOccupancyPercent) { this.predictedOccupancyPercent = predictedOccupancyPercent; }
    public double getCongestionScore() { return congestionScore; }
    public void setCongestionScore(double congestionScore) { this.congestionScore = congestionScore; }
    public String getPeakWindow() { return peakWindow; }
    public void setPeakWindow(String peakWindow) { this.peakWindow = peakWindow; }
    public String getRecommendation() { return recommendation; }
    public void setRecommendation(String recommendation) { this.recommendation = recommendation; }
}
