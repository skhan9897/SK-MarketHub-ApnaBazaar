package com.skmarkethub.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/app")
public class DeploymentStatusController {

    private final Map<String, Object> statusState = new ConcurrentHashMap<>();

    public DeploymentStatusController() {
        statusState.put("deploymentStatus", "LIVE");
        statusState.put("deploymentId", "DEP-20261125-01");
        statusState.put("currentVersion", "1.0.0");
        statusState.put("latestVersion", "2.0.0");
        statusState.put("latestVersionCode", 10);
        statusState.put("updateAvailable", true);
        statusState.put("minimumSupportedVersion", "1.0.0");
        statusState.put("latestApkUrl", "https://sk-markethub-apnabazaar.onrender.com/download-app");
        statusState.put("releaseNotes", "SK-MarketHub v2.0.0 - Official Indian Tricolor Flag Branding, Indian Flag Loader, HD Photography, 360° Photo Rotation, and All-India Address Verification.");
        statusState.put("maintenanceMessage", "SK-MarketHub is being updated. Please wait while we deploy the latest improvements.");
        statusState.put("deploymentStartedAt", Instant.now().toString());
        statusState.put("deploymentCompletedAt", Instant.now().toString());
    }

    @GetMapping("/deployment-status")
    public ResponseEntity<Map<String, Object>> getDeploymentStatus() {
        return ResponseEntity.ok(statusState);
    }

    @PostMapping("/deployment-webhook")
    public ResponseEntity<Map<String, Object>> updateDeploymentStatus(@RequestBody Map<String, Object> body) {
        if (body.containsKey("status")) {
            statusState.put("deploymentStatus", body.get("status").toString().toUpperCase());
        }
        if (body.containsKey("message")) {
            statusState.put("maintenanceMessage", body.get("message").toString());
        }
        return ResponseEntity.ok(statusState);
    }
}
