
package com.awaazmap.app.scanner;

import com.awaazmap.app.ai.OnnxModelService;
import com.awaazmap.app.model.CropScan;
import com.awaazmap.app.service.CropScanHistoryService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/crop-scanner")
public class CropScanController {

    private final CropScanService cropScanService;
    private final OnnxModelService onnxModelService;
    private final CropScanHistoryService cropScanHistoryService;

    public CropScanController(
            CropScanService cropScanService,
            OnnxModelService onnxModelService,
            CropScanHistoryService cropScanHistoryService) {

        this.cropScanService = cropScanService;
        this.onnxModelService = onnxModelService;
        this.cropScanHistoryService = cropScanHistoryService;
    }

    @GetMapping("/status")
    public String scannerStatus() {
        return "AwaazMap AI Crop Scanner is ready!";
    }

    // Upload image and save successful prediction
    @PostMapping("/upload")
    public ResponseEntity<?> uploadCropImage(
            @RequestParam("image") MultipartFile image,
            HttpSession session) {

        Object sessionUserId = session.getAttribute("userId");

        if (!(sessionUserId instanceof Long)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("status", "error",
                            "message", "Please log in to scan a crop image.")
            );
        }

        Long userId = (Long) sessionUserId;
        String validation = cropScanService.validateImage(image);

        if (!"Image uploaded successfully!".equals(validation)) {
            return ResponseEntity.badRequest().body(
                    Map.of("status", "error", "message", validation)
            );
        }

        try {
            Map<String, Object> prediction = onnxModelService.predict(image);

            if ("success".equals(prediction.get("status"))) {
                Object diseaseValue = prediction.get("predictedClass");
                Object confidenceValue = prediction.get("confidence");

                if (diseaseValue instanceof String
                        && !((String) diseaseValue).isBlank()) {

                    Double confidence = confidenceValue instanceof Number
                            ? ((Number) confidenceValue).doubleValue()
                            : null;

                    cropScanHistoryService.saveScan(
                            userId, (String) diseaseValue, confidence
                    );
                }
            }

            return ResponseEntity.ok(prediction);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("status", "error", "message", e.getMessage())
            );
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("status", "error",
                            "message", "Unable to process crop image.")
            );
        }
    }

    // Get scan history of the logged-in user
    @GetMapping("/history")
    public ResponseEntity<?> getScanHistory(HttpSession session) {

        Object sessionUserId = session.getAttribute("userId");

        if (!(sessionUserId instanceof Long)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("status", "error",
                            "message", "Please log in to view scan history.")
            );
        }

        try {
            Long userId = (Long) sessionUserId;
            List<CropScan> scans = cropScanHistoryService.getUserScans(userId);

            List<Map<String, Object>> history = scans.stream()
                    .map(scan -> {
                        Map<String, Object> item = new LinkedHashMap<>();
                        item.put("id", scan.getId());
                        item.put("predictedDisease", scan.getPredictedDisease());
                        item.put("confidence", scan.getConfidence());
                        item.put("scannedAt",
                                scan.getScannedAt() != null
                                        ? scan.getScannedAt().toString()
                                        : null);
                        return item;
                    })
                    .collect(Collectors.toList());

            return ResponseEntity.ok(history);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("status", "error",
                            "message", "Unable to load scan history.")
            );
        }
    }

    // Delete one scan belonging to the logged-in user
    @DeleteMapping("/history/{id}")
    public ResponseEntity<?> deleteScan(
            @PathVariable Long id,
            HttpSession session) {

        Object sessionUserId = session.getAttribute("userId");

        if (!(sessionUserId instanceof Long)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("status", "error",
                            "message", "Please log in to delete scan history.")
            );
        }

        try {
            Long userId = (Long) sessionUserId;
            boolean deleted = cropScanHistoryService.deleteUserScan(id, userId);

            if (!deleted) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                        Map.of("status", "error", "message", "Scan not found.")
                );
            }

            return ResponseEntity.ok(
                    Map.of("status", "success",
                            "message", "Scan history deleted successfully.")
            );

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("status", "error",
                            "message", "Unable to delete scan history.")
            );
        }
    }

    // Delete ALL scans belonging to the logged-in user
    @DeleteMapping("/history")
    public ResponseEntity<?> deleteAllScans(HttpSession session) {

        Object sessionUserId = session.getAttribute("userId");

        if (!(sessionUserId instanceof Long)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("status", "error",
                            "message", "Please log in to delete scan history.")
            );
        }

        try {
            Long userId = (Long) sessionUserId;

            cropScanHistoryService.deleteAllUserScans(userId);

            return ResponseEntity.ok(
                    Map.of("status", "success",
                            "message", "All your scan history has been deleted.")
            );

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("status", "error",
                            "message", "Unable to delete all scan history.")
            );
        }
    }
}
