package com.smartfarmer.controller;

import com.smartfarmer.model.AiReport;
import com.smartfarmer.security.SecurityContextUtil;
import com.smartfarmer.service.AiReportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ai/report")
public class AiReportController {
    private final AiReportService aiReportService;

    public AiReportController(AiReportService aiReportService) {
        this.aiReportService = aiReportService;
    }

    @GetMapping("/{animalId}")
    public AiReport latest(@PathVariable String animalId) {
        SecurityContextUtil.requireRole("FARMER");
        return aiReportService.getLatestForFarmerUsername(SecurityContextUtil.currentUsername(), animalId);
    }

    @GetMapping("/{animalId}/history")
    public List<AiReport> history(@PathVariable String animalId, @RequestParam(name = "limit", defaultValue = "20") int limit) {
        SecurityContextUtil.requireRole("FARMER");
        return aiReportService.getHistoryForFarmerUsername(SecurityContextUtil.currentUsername(), animalId, limit);
    }
}

