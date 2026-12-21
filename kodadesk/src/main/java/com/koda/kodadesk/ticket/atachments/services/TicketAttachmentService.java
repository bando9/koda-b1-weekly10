package com.koda.kodadesk.ticket.atachments.services;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.Semaphore;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.koda.kodadesk.auth.enums.RoleCode;
import com.koda.kodadesk.auth.models.User;
import com.koda.kodadesk.storage.config.FileStorageProperties;
import com.koda.kodadesk.storage.exceptions.AttachmentException;
import com.koda.kodadesk.storage.services.FileStorageService;
import com.koda.kodadesk.storage.services.FileValidationService;
import com.koda.kodadesk.ticket.atachments.dtos.TicketAttachmentResponse;
import com.koda.kodadesk.ticket.atachments.models.AttachmentDownload;
import com.koda.kodadesk.ticket.atachments.models.TicketAttachment;
import com.koda.kodadesk.ticket.atachments.repositories.AttachmentRepository;
import com.koda.kodadesk.ticket.exceptions.AccessDeniedException;
import com.koda.kodadesk.ticket.models.Ticket;
import com.koda.kodadesk.ticket.services.TicketQueryService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketAttachmentService {
    private static final Logger log = LoggerFactory.getLogger(TicketAttachmentService.class);

    private final TicketQueryService ticketQueryService;
    private final AttachmentRepository attachmentRepository;
    private final FileValidationService validationService;
    private final FileStorageService storageService;
    private final FileStorageProperties properties;

    private final Semaphore processingPermits = new Semaphore(4);

    @Transactional(readOnly = true)
    public List<TicketAttachmentResponse> listByTicket(long ticketId, User currentUser) {
        ticketQueryService.findById(ticketId, currentUser);

        boolean canViewInternal = isStaff(currentUser);
        return attachmentRepository.findAllByTicketIdOrderByCreatedAtAsc(ticketId)
                .stream()
                .filter(att -> canViewInternal || !att.isInternalAttachment())
                .map(TicketAttachmentResponse::from)
                .toList();
    }

    @Transactional
    public TicketAttachment upload(long ticketId, MultipartFile file, User currentUser) {
        Ticket ticket = ticketQueryService.findById(ticketId, currentUser);
        var allowedType = validationService.validatedRequest(file);

        if (!processingPermits.tryAcquire()) {
            throw new AttachmentException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "File processing is busy. Please try again later.");
        }

        Path stagedFile = null;

        try {
            stagedFile = Files.createTempFile("kodadesk-upload-", ".tmp");
            long actualSize = copyBounded(file, stagedFile);
            validationService.validateContent(stagedFile, allowedType);

            UUID fileId = UUID.randomUUID();
            String originalFilename = sanitizeFilename(file.getOriginalFilename());
            String fileExtension = extractExtension(originalFilename, allowedType.contentType());
            String storedFilename = fileId + "." + fileExtension;
            String storagePath = Path.of(properties.rootDirectory()).resolve(storedFilename).toString();
            String checksum = computeSha256(stagedFile);

            storageService.store(fileId, stagedFile);

            TicketAttachment attachment = new TicketAttachment(
                    ticket,
                    null,
                    currentUser,
                    originalFilename,
                    storedFilename,
                    storagePath,
                    allowedType.contentType(),
                    fileExtension,
                    actualSize,
                    checksum);

            try {
                TicketAttachment saved = attachmentRepository.saveAndFlush(attachment);
                log.info("Attachment uploaded: id={}, storedFilename={}, ticketId={}, size={}",
                        saved.getId(), storedFilename, ticketId, actualSize);
                return saved;
            } catch (RuntimeException e) {
                try {
                    storageService.delete(fileId);
                } catch (IOException cleanupError) {
                    e.addSuppressed(cleanupError);
                    log.error("Attachment compensation failed for fileId={}", fileId, cleanupError);
                }
                throw e;
            }

        } catch (IOException e) {
            throw new UncheckedIOException("Unable to process attachment", e);
        } finally {
            cleanup(stagedFile);
            processingPermits.release();
        }
    }

    @Transactional(readOnly = true)
    public AttachmentDownload download(long ticketId, long attachmentId, User currentUser) {
        ticketQueryService.findById(ticketId, currentUser);

        TicketAttachment attachment = attachmentRepository.findWithAccessInfoById(attachmentId)
                .filter(item -> item.getTicket().getId().equals(ticketId))
                .orElseThrow(() -> new AttachmentException(
                        HttpStatus.NOT_FOUND,
                        "Attachment not found"));

        if (attachment.isInternalAttachment() && !isStaff(currentUser)) {
            throw new AccessDeniedException("You do not have permission to download internal attachments");
        }

        try {
            String rawUuid = attachment.getStoredFilename().split("\\.")[0];
            Resource resource = storageService.load(UUID.fromString(rawUuid));

            return new AttachmentDownload(attachment, resource);
        } catch (IOException e) {
            throw new UncheckedIOException("Unable to load attachment", e);
        }
    }

    private boolean isStaff(User user) {
        return user.hasRole(RoleCode.AGENT)
                || user.hasRole(RoleCode.SUPERVISOR)
                || user.hasRole(RoleCode.ADMIN);
    }

    private String sanitizeFilename(String filename) {
        if (filename == null || filename.isBlank()) {
            return "file";
        }
        return Path.of(filename).getFileName().toString().strip();
    }

    private String extractExtension(String filename, String contentType) {
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex > 0 && dotIndex < filename.length() - 1) {
            return filename.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
        }
        return contentType.contains("/") ? contentType.substring(contentType.indexOf('/') + 1) : "bin";
    }

    private String computeSha256(Path file) throws IOException {
        try (InputStream in = Files.newInputStream(file)) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }

    private long copyBounded(MultipartFile file, Path destination) throws IOException {
        long total = 0;
        long maximum = properties.maxFileSizeBytes();

        try (InputStream input = file.getInputStream();
                OutputStream output = Files.newOutputStream(destination)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = input.read(buffer)) != -1) {
                if (bytesRead > maximum - total) {
                    throw new AttachmentException(
                            HttpStatus.CONTENT_TOO_LARGE,
                            "File exceeds maximum allowed size");
                }
                output.write(buffer, 0, bytesRead);
                total += bytesRead;
            }
        }

        if (total == 0) {
            throw new AttachmentException(HttpStatus.BAD_REQUEST, "File must not be empty");
        }
        return total;
    }

    private void cleanup(Path stagedFile) {
        if (stagedFile == null)
            return;
        try {
            Files.deleteIfExists(stagedFile);
        } catch (IOException e) {
            log.warn("Unable to clean upload staging file", e);
        }
    }

}
