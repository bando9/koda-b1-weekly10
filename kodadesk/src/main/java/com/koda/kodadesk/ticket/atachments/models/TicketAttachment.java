package com.koda.kodadesk.ticket.atachments.models;

import java.time.OffsetDateTime;
import java.util.Objects;

import org.springframework.data.annotation.Id;

import com.koda.kodadesk.ticket.models.Ticket;
import com.koda.kodadesk.ticketComment.models.TicketComment;
import com.koda.kodadesk.user.models.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "ticket_attachments")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TicketAttachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comment_id")
    private TicketComment comment;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uploaded_by", nullable = false)
    private User uploadedBy;

    @NotBlank
    @Size(max = 255)
    @Column(name = "original_filename", nullable = false, length = 255)
    private String originalFilename;

    @NotBlank
    @Size(max = 255)
    @Column(name = "stored_filename", nullable = false, unique = true, length = 255)
    private String storedFilename;

    @NotBlank
    @Size(max = 500)
    @Column(name = "storage_path", nullable = false, length = 500)
    private String storagePath;

    @NotBlank
    @Size(max = 100)
    @Column(name = "content_type", nullable = false, length = 100)
    private String contentType;

    @NotBlank
    @Size(max = 20)
    @Column(name = "file_extension", nullable = false, length = 20)
    private String fileExtension;

    @Positive
    @Column(name = "file_size", nullable = false)
    private long fileSize;

    @NotBlank
    @Size(max = 128)
    @Column(name = "checksum", nullable = false, length = 128)
    private String checksum;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    public TicketAttachment(
            Ticket ticket,
            TicketComment comment,
            User uploadedBy,
            String originalFilename,
            String storedFilename,
            String storagePath,
            String contentType,
            String fileExtension,
            long fileSize,
            String checksum) {
        this.ticket = Objects.requireNonNull(ticket, "Ticket is required");
        this.comment = comment;
        this.uploadedBy = Objects.requireNonNull(uploadedBy, "Uploader is required");
        this.originalFilename = originalFilename;
        this.storedFilename = storedFilename;
        this.storagePath = storagePath;
        this.contentType = contentType;
        this.fileExtension = fileExtension;
        this.fileSize = fileSize;
        this.checksum = checksum;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = OffsetDateTime.now();
    }

    public boolean isInternalAttachment() {
        return this.comment != null && this.comment.isInternal();
    }
}
