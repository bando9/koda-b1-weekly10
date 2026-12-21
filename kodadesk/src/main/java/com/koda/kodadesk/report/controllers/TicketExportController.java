package com.koda.kodadesk.report.controllers;

import java.util.Map;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/tickets/export")
@ConditionalOnProperty(prefix = "kodadesk.export", name = "enabled", havingValue = "true", matchIfMissing = false)
public class TicketExportController {

    @GetMapping("/status")
    public Map<String, Boolean> status() {
        return Map.of("enable", true);
    }
}
