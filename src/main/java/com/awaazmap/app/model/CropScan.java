
package com.awaazmap.app.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "crop_scans")
public class CropScan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "predicted_disease", nullable = false)
    private String predictedDisease;

    @Column(name = "confidence")
    private Double confidence;

    @Column(name = "scanned_at", nullable = false)
    private LocalDateTime scannedAt;

    public CropScan() {
    }

    public CropScan(User user, String predictedDisease, Double confidence) {
        this.user = user;
        this.predictedDisease = predictedDisease;
        this.confidence = confidence;
        this.scannedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public String getPredictedDisease() {
        return predictedDisease;
    }

    public Double getConfidence() {
        return confidence;
    }

    public LocalDateTime getScannedAt() {
        return scannedAt;
    }
}
