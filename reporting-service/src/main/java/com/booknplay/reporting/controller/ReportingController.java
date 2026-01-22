package com.booknplay.reporting.controller;

import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.nio.file.Path;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportingController {

    private final String outputDir;

    public ReportingController(@org.springframework.beans.factory.annotation.Value("${booknplay.reporting.output-dir:reports}") String outputDir) {
        this.outputDir = outputDir;
    }

    @GetMapping("/{date}")
    public ResponseEntity<FileSystemResource> getReport(@PathVariable String date) {
        Path file = Path.of(outputDir, "financial-report-" + date + ".csv");
        File resource = file.toFile();
        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + resource.getName())
                .contentLength(resource.length())
                .contentType(MediaType.TEXT_PLAIN)
                .body(new FileSystemResource(resource));
    }
}

