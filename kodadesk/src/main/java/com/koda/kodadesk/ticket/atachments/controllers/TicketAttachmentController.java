package com.koda.kodadesk.ticket.atachments.controllers;

import java.net.URI;
import java.nio.charset.StandardCharsets;

import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

import com.koda.kodadesk.auth.models.User;
import com.koda.kodadesk.auth.security.CurrentUserProvider;
import com.koda.kodadesk.ticket.atachments.dtos.TicketAttachmentResponse;
import com.koda.kodadesk.ticket.atachments.services.TicketAttachmentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

@RestController
@Profile("dev")
@Tag(name = "Ticket attachment", description = "Ticket upload and download API")
@RequestMapping("api/tickets/{ticketId}/attachments")
@RequiredArgsConstructor
public class TicketAttachmentController {
        private final TicketAttachmentService service;
        private final CurrentUserProvider currentUserProvider;

        @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
        @Operation(summary = "Upload attachment to a ticket")
        public ResponseEntity<TicketAttachmentResponse> upload(
                        @PathVariable @Positive long ticketId,
                        @RequestParam("file") MultipartFile file) {

                User currnetUser = currentUserProvider.getCurrentUser();
                var attachment = service.upload(ticketId, file, currnetUser);

                URI location = UriComponentsBuilder
                                .fromPath("/api/tickets/{ticketId}" + "/attachments/{fileId}/download")
                                .buildAndExpand(ticketId, attachment.getId())
                                .toUri();

                return ResponseEntity.created(location).body(TicketAttachmentResponse.from(attachment));
        }

        @GetMapping("/{attachmentId}/download")
        @Operation(summary = "Download attachment from ticket")
        public ResponseEntity<Resource> download(
                        @PathVariable @Positive long ticketId,
                        @PathVariable @Positive long attachmentId) {
                User currentUser = currentUserProvider.getCurrentUser();
                var result = service.download(ticketId, attachmentId, currentUser);

                var metadata = result.metadata();
                String disposition = ContentDisposition.attachment()
                                .filename(metadata.getOriginalFilename(), StandardCharsets.UTF_8)
                                .build()
                                .toString();

                return ResponseEntity.ok()
                                .contentType(MediaType.parseMediaType(metadata.getContentType()))
                                .contentLength(metadata.getFileSize())
                                .header(HttpHeaders.CONTENT_DISPOSITION, disposition)
                                .header("X-Content-Type-Options", "nosniff")
                                .cacheControl(CacheControl.noStore())
                                .body(result.resource());
        }
}
