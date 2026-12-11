package com.koda.kodadesk.ticket.atachments.services;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.Semaphore;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.koda.kodadesk.storage.config.FileStorageProperties;
import com.koda.kodadesk.storage.exceptions.AttachmentException;
import com.koda.kodadesk.storage.services.FileStorageService;
import com.koda.kodadesk.storage.services.FileValidationService;
import com.koda.kodadesk.ticket.atachments.models.AttachmentDownload;
import com.koda.kodadesk.ticket.atachments.models.TicketAttachment;
import com.koda.kodadesk.ticket.atachments.repositories.AttachmentRepository;
import com.koda.kodadesk.ticket.exceptions.ResourceNotFoundException;
import com.koda.kodadesk.ticket.repositories.TicketRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketAttachmentService {
    private static final Logger log = LoggerFactory.getLogger(TicketAttachmentService.class);
    private final TicketRepository ticketRepository;
    private final AttachmentRepository attachmentRepository;
    private final FileValidationService validationService;
    private final FileStorageService storageService;
    private final FileStorageProperties properties;

    private final Semaphore processingPermits = new Semaphore(4);

    public TicketAttachment upload(
            long ticketId,
            MultipartFile file) {
        requireTicket(ticketId);

        var allowedType = validationService.validatedRequest(file);

        if (!processingPermits.tryAcquire()) {
            throw new AttachmentException(HttpStatus.SERVICE_UNAVAILABLE,
                    "File processing is busy. Please try again later.");
        }

        Path stagedFile = null;

        try {
            stagedFile = Files.createTempFile(
                    "kodastore-upload-",
                    ".tmp");

            long actualSize = copyBounded(
                    file,
                    stagedFile);

            validationService.validateContent(
                    stagedFile,
                    allowedType);

            UUID fileId = UUID.randomUUID();

            var attachment = new TicketAttachment(
                    fileId,
                    ticketId,
                    file.getOriginalFilename(),
                    allowedType.contentType(),
                    actualSize,
                    Instant.now());

            storageService.store(
                    fileId,
                    stagedFile);

            try {

                if (!attachmentRepository
                        .insertIfAbsent(attachment)) {

                    throw new IllegalStateException(
                            "Attachment identifier already exists");
                }

            } catch (RuntimeException e) {

                try {

                    storageService.delete(fileId);

                } catch (IOException cleanupError) {

                    e.addSuppressed(cleanupError);

                    log.error(
                            "Attachment compensation failed",
                            cleanupError);
                }

                throw e;
            }

            log.info(
                    "Attachment uploaded: fileId={}, ticketId={}, size={}",
                    fileId,
                    ticketId,
                    actualSize);

            return attachment;

        } catch (IOException e) {

            throw new UncheckedIOException(
                    "Unable to process attachment",
                    e);

        } finally {

            cleanup(stagedFile);

            processingPermits.release();
        }
    }

    public AttachmentDownload download(
            long ticketId,
            UUID fileId) {

        requireTicket(ticketId);

        TicketAttachment attachment = attachmentRepository.findById(fileId)

                .filter(item -> item.ticketId() == ticketId)

                .orElseThrow(() -> new AttachmentException(
                        HttpStatus.NOT_FOUND,
                        "Attachment not found"));

        try {

            Resource resource = storageService.load(attachment.id());

            return new AttachmentDownload(
                    attachment,
                    resource);

        } catch (IOException e) {

            throw new UncheckedIOException(
                    "Unable to load attachment",
                    e);
        }
    }

    private void requireTicket(long ticketId) {
        if (ticketId <= 0) {
            throw new AttachmentException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid ticket ID");
        }
        ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("ticket with ID " + ticketId + " not found"));
    }

    private long copyBounded(
            MultipartFile file,
            Path destination)
            throws IOException {

        long total = 0;

        long maximum = properties.maxFileSizeBytes();

        try (
                InputStream input = file.getInputStream();

                OutputStream output = Files.newOutputStream(destination)) {

            byte[] buffer = new byte[8192];

            int bytesRead;

            while ((bytesRead = input.read(buffer)) != -1) {

                if (bytesRead > maximum - total) {

                    throw new AttachmentException(
                            HttpStatus.CONTENT_TOO_LARGE,
                            "File exceeds maximum allowed size");
                }

                output.write(
                        buffer,
                        0,
                        bytesRead);

                total += bytesRead;
            }
        }

        if (total == 0) {

            throw new AttachmentException(
                    HttpStatus.BAD_REQUEST,
                    "File must not be empty");
        }

        return total;
    }

    private void cleanup(Path stagedFile) {

        if (stagedFile == null) {

            return;
        }

        try {

            Files.deleteIfExists(stagedFile);

        } catch (IOException e) {

            log.warn(
                    "Unable to clean upload staging file",
                    e);
        }
    }

}
