
package com.awaazmap.app.service;

import com.awaazmap.app.model.CropScan;
import com.awaazmap.app.model.User;
import com.awaazmap.app.repository.CropScanRepository;
import com.awaazmap.app.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CropScanHistoryService {

    private final CropScanRepository cropScanRepository;
    private final UserRepository userRepository;

    public CropScanHistoryService(
            CropScanRepository cropScanRepository,
            UserRepository userRepository) {

        this.cropScanRepository = cropScanRepository;
        this.userRepository = userRepository;
    }

    public void saveScan(
            Long userId,
            String predictedDisease,
            Double confidence) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found."));

        CropScan scan = new CropScan(
                user,
                predictedDisease,
                confidence
        );

        cropScanRepository.save(scan);
    }

    public List<CropScan> getUserScans(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found."));

        return cropScanRepository.findByUserOrderByScannedAtDesc(user);
    }

    // Delete only if the scan belongs to this user
    @Transactional
    public boolean deleteUserScan(Long scanId, Long userId) {

        Optional<CropScan> optionalScan =
                cropScanRepository.findById(scanId);

        if (optionalScan.isEmpty()) {
            return false;
        }

        CropScan scan = optionalScan.get();

        if (!scan.getUser().getId().equals(userId)) {
            return false;
        }

        cropScanRepository.delete(scan);

        return true;
    }

    // Delete all scans belonging to one user
    @Transactional
    public void deleteAllUserScans(Long userId) {

        cropScanRepository.deleteAllByUserId(userId);
    }
}
