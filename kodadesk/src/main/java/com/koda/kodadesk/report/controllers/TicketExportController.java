package com.koda.kodadesk.report.controllers;

import java.util.Map;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.koda.kodadesk.report.services.TicketExportService;
import com.koda.kodadesk.ticket.dtos.TicketFilterRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("api/tickets/export")
@ConditionalOnProperty(prefix = "kodadesk.export", name = "enabled", havingValue = "true", matchIfMissing = false)
@Tag(name = "Reports & Export", description = "Export ticket report CSV filtering and access scope")
@RequiredArgsConstructor
public class TicketExportController {
    private final TicketExportService exportService;

    @GetMapping("/status")
    @Operation(summary = "Check status export")
    public Map<String, Boolean> status() {
        return Map.of("enable", true);
    }

    @Operation(summary = "Export Ticket to CSV", description = "Download ticket report in format UTF-8 CSV by filter and access scope.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "File CSV success downloaded", content = @Content(mediaType = "text/csv", schema = @Schema(type = "string", format = "binary"))),
            @ApiResponse(responseCode = "400", description = "Invalid parameter filter", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Unauthenticated", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/csv")
    public ResponseEntity<byte[]> exportCsv(@ModelAttribute TicketFilterRequest filter) {
        byte[] csvBytes = exportService.exportTicketsCsv(filter);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"tickets-export.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csvBytes);
    }
}
