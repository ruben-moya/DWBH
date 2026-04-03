package com.cisco.gctechops.wellnesshub.controllers.rest;

import com.cisco.gctechops.wellnesshub.services.CsvExportService;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@Controller()
@RequestMapping("/admin/csv")
@RateLimiter(name = "RestApiLimiter")
public class CsvController {
    @Autowired
    private CsvExportService csvExportService;

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportToCsv() {
        try {
            byte[] bytes = csvExportService.exportToCsv();

            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Type",
                        "text/csv");

            headers.add("Content-Disposition",
                        "attachment; filename=" + csvExportService.createFileName());

            return new ResponseEntity<>(bytes,
                                        headers,
                                        HttpStatus.OK);
        } catch (IOException e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
