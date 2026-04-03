package com.cisco.gctechops.wellnesshub.controllers.rest;

import com.cisco.gctechops.wellnesshub.services.TrafficDataExportService;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.IOException;

@Controller
@RequestMapping("/admin/traffic-data")
@RateLimiter(name = "RestApiLimiter")
@Slf4j
public class TrafficDataExportController {

    @Autowired
    private TrafficDataExportService trafficDataExportService;

    /**
     * Exports traffic data to CSV. IP fields are anonymised at ingest (per-UTC-day HMAC).
     */
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportAnonymizedTrafficData() {
        try {
            log.info("Starting traffic data export");
            byte[] csvData = trafficDataExportService.exportToCsv();

            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_TYPE, "text/csv; charset=UTF-8");
            headers.add(HttpHeaders.CONTENT_DISPOSITION, 
                       "attachment; filename=" + trafficDataExportService.createFileName());

            log.info("Traffic data export completed successfully");
            return new ResponseEntity<>(csvData, headers, HttpStatus.OK);
        } catch (IOException e) {
            log.error("Failed to export traffic data", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}

