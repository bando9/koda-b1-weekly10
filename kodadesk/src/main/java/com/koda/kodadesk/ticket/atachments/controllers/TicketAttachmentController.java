package com.koda.kodadesk.ticket.atachments.controllers;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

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

import com.koda.kodadesk.ticket.atachments.dtos.TicketAttachmentResponse;
import com.koda.kodadesk.ticket.atachments.services.TicketAttachmentService;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@Profile("dev")
@Tag(name = "Ticket attachment", description = "Ticket upload and download API")
@RequestMapping("api/v1/tickets/{ticketId}/attachments")
@RequiredArgsConstructor
public class TicketAttachmentController {
        private final TicketAttachmentService service;

        @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
        public ResponseEntity<TicketAttachmentResponse> upload(

                        @PathVariable("ticketId") long ticketId,

                        @RequestParam("file") MultipartFile file) {

                // Menjalankan business logic upload.
                var attachment = service.upload(ticketId, file);

                // Membuat URL untuk mengakses file.
                URI location = UriComponentsBuilder

                                .fromPath(
                                                "/api/v1/tickets/{ticketId}"
                                                                + "/attachments/{fileId}/download")

                                .buildAndExpand(
                                                ticketId,
                                                attachment.id())

                                .toUri();

                // Mengembalikan status 201 Created.
                return ResponseEntity
                                .created(location)
                                .body(
                                                TicketAttachmentResponse.from(
                                                                attachment));
        }

        // ==============================
        // DOWNLOAD ATTACHMENT
        // ==============================

        @GetMapping("/{fileId}/download")
        public ResponseEntity<Resource> download(

                        @PathVariable("ticketId") long ticketId,

                        @PathVariable("fileId") UUID fileId) {

                // Mengambil metadata dan resource file.
                var result = service.download(ticketId, fileId);

                var metadata = result.metadata();

                // Menentukan nama file ketika di-download.
                String disposition = ContentDisposition

                                .attachment()

                                .filename(
                                                metadata.originalFilename(),
                                                StandardCharsets.UTF_8)

                                .build()
                                .toString();

                return ResponseEntity.ok()

                                // Menentukan tipe file.
                                .contentType(
                                                MediaType.parseMediaType(
                                                                metadata.contentType()))

                                // Menentukan ukuran file.
                                .contentLength(metadata.fileSize())

                                // Menginstruksikan browser untuk download.
                                .header(
                                                HttpHeaders.CONTENT_DISPOSITION,
                                                disposition)

                                // Mencegah MIME Type sniffing.
                                .header(
                                                "X-Content-Type-Options",
                                                "nosniff")

                                // Mencegah penyimpanan response pada cache.
                                .cacheControl(CacheControl.noStore())

                                // Mengirimkan resource file.
                                .body(result.resource());
        }
}
