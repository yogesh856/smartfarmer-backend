package com.smartfarmer.controller;

import com.smartfarmer.model.Alert;
import com.smartfarmer.security.SecurityContextUtil;
import com.smartfarmer.service.AlertService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {
    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping
    public List<Alert> list(@RequestParam(name = "limit", defaultValue = "50") int limit) {
        SecurityContextUtil.requireRole("FARMER");
        int capped = Math.max(1, Math.min(limit, 200));
        return alertService.listForFarmerUsername(SecurityContextUtil.currentUsername(), capped);
    }

    @PutMapping("/{id}/read")
    public void markRead(@PathVariable("id") String id) {
        SecurityContextUtil.requireRole("FARMER");
        alertService.markReadForFarmerUsername(SecurityContextUtil.currentUsername(), id);
    }

    @GetMapping("/unread/count")
    public long unreadCount() {
        SecurityContextUtil.requireRole("FARMER");
        return alertService.unreadCountForFarmerUsername(SecurityContextUtil.currentUsername());
    }

    @GetMapping("/{id}")
    public Alert getOne(@PathVariable("id") String id) {
        SecurityContextUtil.requireRole("FARMER");
        return alertService.getForFarmerUsername(SecurityContextUtil.currentUsername(), id);
    }
}

