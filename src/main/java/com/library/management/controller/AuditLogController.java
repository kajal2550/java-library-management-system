package com.library.management.controller;

import com.library.management.service.AuditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/audit-logs")
public class AuditLogController {

    private final AuditService auditService;

    @Autowired
    public AuditLogController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping
    public String viewAuditLogs(Model model) {
        model.addAttribute("logs", auditService.getRecentLogs());
        model.addAttribute("activePage", "audit-logs");
        return "audit-logs";
    }
}
